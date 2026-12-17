package com.ams.easygo.service;

import com.ams.easygo.dto.booking.*;
import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.entity.Booking;
import com.ams.easygo.entity.Carrier;
import com.ams.easygo.entity.Flight;
import com.ams.easygo.entity.FlightSchedule;
import com.ams.easygo.entity.User;
import com.ams.easygo.entity.enums.BookingStatus;
import com.ams.easygo.entity.enums.CustomerCategory;
import com.ams.easygo.entity.enums.SeatCategory;
import com.ams.easygo.exception.BusinessRuleException;
import com.ams.easygo.exception.InsufficientSeatsException;
import com.ams.easygo.exception.ResourceNotFoundException;
import com.ams.easygo.repository.BookingRepository;
import com.ams.easygo.repository.FlightScheduleRepository;
import com.ams.easygo.repository.UserRepository;
import com.ams.easygo.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final FlightScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService notificationService;

    public BookingService(
            BookingRepository bookingRepository,
            FlightScheduleRepository scheduleRepository,
            UserRepository userRepository,
            EmailNotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public PageResponse<AvailableFlightResponse> searchAvailableFlights(
            FlightSearchRequest request, Pageable pageable) {
        return PageResponse.from(
                scheduleRepository.searchAvailableFlights(
                        request.origin().trim(),
                        request.destination().trim(),
                        request.dateOfTravel(),
                        pageable
                ).map(AvailableFlightResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public FareQuoteResponse quoteFare(BookingRequest request, UserPrincipal principal) {
        verifyUserAccess(request.userId(), principal);

        FlightSchedule schedule = scheduleRepository
                .findForUpdateByFlightIdAndDateOfTravel(request.flightId(), request.dateOfTravel())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No flight schedule found for flight " + request.flightId()
                                + " on " + request.dateOfTravel()));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));

        return computeFareQuote(
                schedule.getFlight().getAirFare(),
                schedule.getFlight().getCarrier(),
                user.getCustomerCategory(),
                request.seatCategory(),
                request.noOfSeats(),
                request.dateOfTravel()
        );
    }

    @Transactional
    public BookingResponse createBooking(
            BookingRequest request, String idempotencyKey, UserPrincipal principal) {
        verifyUserAccess(request.userId(), principal);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<Booking> existing = bookingRepository
                    .findWithDetailsByIdempotencyKey(idempotencyKey.trim());
            if (existing.isPresent()) {
                log.info("Returning idempotent booking id={} for key={}",
                        existing.get().getBookingId(), idempotencyKey);
                return BookingResponse.from(existing.get());
            }
        }

        FlightSchedule schedule = scheduleRepository
                .findForUpdateByFlightIdAndDateOfTravel(request.flightId(), request.dateOfTravel())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No flight schedule found for flight " + request.flightId()
                                + " on " + request.dateOfTravel()));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));

        Flight flight = schedule.getFlight();
        validateAndReserveSeats(flight, schedule, request.seatCategory(), request.noOfSeats());

        FareQuoteResponse quote = computeFareQuote(
                flight.getAirFare(),
                flight.getCarrier(),
                user.getCustomerCategory(),
                request.seatCategory(),
                request.noOfSeats(),
                request.dateOfTravel()
        );

        Booking booking = new Booking();
        booking.setFlight(flight);
        booking.setUser(user);
        booking.setNoOfSeats(request.noOfSeats());
        booking.setSeatCategory(request.seatCategory());
        booking.setDateOfTravel(request.dateOfTravel());
        booking.setArrivalTime(schedule.getArrivalTime());
        booking.setDepartureTime(schedule.getDepartureTime());
        booking.setBookingStatus(BookingStatus.BOOKED);
        booking.setBookingAmount(quote.finalTotalAmount());
        booking.setPassengerNames(request.passengerNames());
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            booking.setIdempotencyKey(idempotencyKey.trim());
        }

        Booking saved = bookingRepository.save(booking);
        scheduleRepository.save(schedule);

        log.info("Created booking id={} userId={} flightId={} seats={} amount={}",
                saved.getBookingId(), user.getUserId(), flight.getFlightId(),
                request.noOfSeats(), quote.finalTotalAmount());

        notificationService.sendBookingConfirmation(
                user.getEmailId(), saved.getBookingId(), flight.getFlightName(), quote.finalTotalAmount());

        return BookingResponse.from(saved);
    }

    @Transactional
    public BookingCancellationResponse cancelBooking(Long bookingId, UserPrincipal principal) {
        Booking booking = bookingRepository.findWithDetailsByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        verifyUserAccess(booking.getUser().getUserId(), principal);

        if (booking.getBookingStatus() != BookingStatus.BOOKED) {
            throw new BusinessRuleException(
                    "Only active BOOKED reservations can be cancelled. Current status: " + booking.getBookingStatus());
        }

        double refundAmount = calculateRefundAmount(booking);

        scheduleRepository.findForUpdateByFlightIdAndDateOfTravel(
                booking.getFlight().getFlightId(),
                booking.getDateOfTravel()
        ).ifPresent(schedule -> {
            releaseSeats(schedule, booking.getSeatCategory(), booking.getNoOfSeats());
            scheduleRepository.save(schedule);
        });

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setRefundAmount(refundAmount);
        bookingRepository.save(booking);

        log.info("Cancelled booking id={} refund={}", bookingId, refundAmount);
        notificationService.sendBookingCancellation(
                booking.getUser().getEmailId(), bookingId, refundAmount);

        return new BookingCancellationResponse(
                booking.getBookingId(),
                booking.getBookingStatus(),
                booking.getBookingAmount(),
                refundAmount
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getUpcomingBookings(Long userId, Pageable pageable) {
        ensureUserExists(userId);
        return PageResponse.from(
                bookingRepository.findUpcomingBookings(userId, BookingStatus.BOOKED, LocalDate.now(), pageable)
                        .map(BookingResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getCompletedBookings(Long userId, Pageable pageable) {
        ensureUserExists(userId);
        return PageResponse.from(
                bookingRepository.findCompletedBookings(userId, LocalDate.now(), pageable)
                        .map(BookingResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getCancelledBookings(Long userId, Pageable pageable) {
        ensureUserExists(userId);
        return PageResponse.from(
                bookingRepository.findByUserUserIdAndBookingStatus(userId, BookingStatus.CANCELLED, pageable)
                        .map(BookingResponse::from)
        );
    }

    private void verifyUserAccess(Long targetUserId, UserPrincipal principal) {
        if (principal == null) return;
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !principal.getUserId().equals(targetUserId)) {
            throw new AccessDeniedException("You do not have permission to act on behalf of another user");
        }
    }

    private void ensureUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
    }

    private void validateAndReserveSeats(
            Flight flight, FlightSchedule schedule, SeatCategory category, int requestedSeats) {
        int available = switch (category) {
            case ECONOMY -> flight.getSeatCapacityEconomyClass() - schedule.getEconomyClassBookedCount();
            case BUSINESS -> flight.getSeatCapacityBusinessClass() - schedule.getBusinessClassBookedCount();
            case EXECUTIVE -> flight.getSeatCapacityExecutiveClass() - schedule.getExecutiveClassBookedCount();
        };

        if (available < requestedSeats) {
            throw new InsufficientSeatsException(
                    "Insufficient " + category + " seats available. Requested: "
                            + requestedSeats + ", Available: " + Math.max(0, available));
        }

        switch (category) {
            case ECONOMY -> schedule.setEconomyClassBookedCount(
                    schedule.getEconomyClassBookedCount() + requestedSeats);
            case BUSINESS -> schedule.setBusinessClassBookedCount(
                    schedule.getBusinessClassBookedCount() + requestedSeats);
            case EXECUTIVE -> schedule.setExecutiveClassBookedCount(
                    schedule.getExecutiveClassBookedCount() + requestedSeats);
        }
    }

    private void releaseSeats(FlightSchedule schedule, SeatCategory category, int seats) {
        switch (category) {
            case ECONOMY -> schedule.setEconomyClassBookedCount(
                    Math.max(0, schedule.getEconomyClassBookedCount() - seats));
            case BUSINESS -> schedule.setBusinessClassBookedCount(
                    Math.max(0, schedule.getBusinessClassBookedCount() - seats));
            case EXECUTIVE -> schedule.setExecutiveClassBookedCount(
                    Math.max(0, schedule.getExecutiveClassBookedCount() - seats));
        }
    }

    private FareQuoteResponse computeFareQuote(
            double baseAirFare,
            Carrier carrier,
            CustomerCategory customerCategory,
            SeatCategory seatCategory,
            int noOfSeats,
            LocalDate dateOfTravel) {

        List<String> appliedDiscounts = new ArrayList<>();
        double classMultiplier = switch (seatCategory) {
            case ECONOMY -> 1.0;
            case BUSINESS -> 2.0;
            case EXECUTIVE -> 5.0;
        };

        double grossTotal = Math.round(noOfSeats * baseAirFare * classMultiplier * 100.0) / 100.0;

        double membershipDiscountPct = 0.0;
        if (customerCategory != null) {
            membershipDiscountPct = switch (customerCategory) {
                case SILVER -> carrier.getSilverUserDiscount();
                case GOLD -> carrier.getGoldUserDiscount();
                case PLATINUM -> carrier.getPlatinumUserDiscount();
            };
            if (membershipDiscountPct > 0) {
                appliedDiscounts.add(customerCategory.name() + " Tier (" + membershipDiscountPct + "%)");
            }
        }
        double priceAfterMembership = baseAirFare * (1.0 - membershipDiscountPct / 100.0);

        long daysInAdvance = ChronoUnit.DAYS.between(LocalDate.now(), dateOfTravel);
        double advanceDiscountPct = 0.0;
        if (daysInAdvance >= 90) {
            advanceDiscountPct = carrier.getDiscountPercentageNinetyDaysAdvanceBooking();
            if (advanceDiscountPct > 0) appliedDiscounts.add("90+ Days Advance (" + advanceDiscountPct + "%)");
        } else if (daysInAdvance >= 60) {
            advanceDiscountPct = carrier.getDiscountPercentageSixtyDaysAdvanceBooking();
            if (advanceDiscountPct > 0) appliedDiscounts.add("60+ Days Advance (" + advanceDiscountPct + "%)");
        } else if (daysInAdvance >= 30) {
            advanceDiscountPct = carrier.getDiscountPercentageThirtyDaysAdvanceBooking();
            if (advanceDiscountPct > 0) appliedDiscounts.add("30+ Days Advance (" + advanceDiscountPct + "%)");
        }
        double priceAfterAdvance = priceAfterMembership * (1.0 - advanceDiscountPct / 100.0);

        if (noOfSeats >= 10) {
            double bulkPct = carrier.getBulkBookingDiscount();
            if (bulkPct > 0) {
                appliedDiscounts.add("Bulk 10+ Seats (" + bulkPct + "%)");
                priceAfterAdvance *= (1.0 - bulkPct / 100.0);
            }
        }

        double finalTotal = Math.round(noOfSeats * priceAfterAdvance * classMultiplier * 100.0) / 100.0;
        double totalDiscount = Math.max(0.0, Math.round((grossTotal - finalTotal) * 100.0) / 100.0);

        return new FareQuoteResponse(
                baseAirFare,
                classMultiplier,
                grossTotal,
                totalDiscount,
                finalTotal,
                appliedDiscounts
        );
    }

    private double calculateRefundAmount(Booking booking) {
        Carrier carrier = booking.getFlight().getCarrier();
        long daysUntilTravel = ChronoUnit.DAYS.between(LocalDate.now(), booking.getDateOfTravel());

        double deductionPct;
        if (daysUntilTravel > 20) {
            deductionPct = carrier.getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate();
        } else if (daysUntilTravel > 10) {
            deductionPct = carrier.getRefundPercentageForTicketCancellation10DaysBeforeTravelDate();
        } else if (daysUntilTravel > 2) {
            deductionPct = carrier.getRefundPercentageForTicketCancellation2DaysBeforeTravelDate();
        } else {
            return 0.0;
        }

        double refund = booking.getBookingAmount() * (1.0 - deductionPct / 100.0);
        return Math.max(0.0, Math.round(refund * 100.0) / 100.0);
    }
}
