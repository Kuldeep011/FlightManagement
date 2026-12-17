package com.ams.easygo.booking.service;

import com.ams.easygo.booking.client.AuthServiceClient;
import com.ams.easygo.booking.client.FlightServiceClient;
import com.ams.easygo.booking.dto.*;
import com.ams.easygo.booking.dto.common.PageResponse;
import com.ams.easygo.booking.entity.Booking;
import com.ams.easygo.booking.entity.enums.BookingStatus;
import com.ams.easygo.booking.entity.enums.SeatCategory;
import com.ams.easygo.booking.exception.BusinessRuleException;
import com.ams.easygo.booking.exception.ResourceNotFoundException;
import com.ams.easygo.booking.repository.BookingRepository;
import com.ams.easygo.booking.security.AuthPrincipal;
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
    private final FlightServiceClient flightClient;
    private final AuthServiceClient authClient;
    private final EmailNotificationService notificationService;

    public BookingService(
            BookingRepository bookingRepository,
            FlightServiceClient flightClient,
            AuthServiceClient authClient,
            EmailNotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.flightClient = flightClient;
        this.authClient = authClient;
        this.notificationService = notificationService;
    }

    public PageResponse<AvailableFlightResponse> searchAvailableFlights(
            FlightSearchRequest request, Pageable pageable) {
        String sortBy = pageable.getSort().stream().findFirst().map(o -> o.getProperty()).orElse("departureTime");
        String sortDir = pageable.getSort().stream().findFirst().map(o -> o.getDirection().name().toLowerCase()).orElse("asc");
        return flightClient.searchFlights(
                request.origin().trim(), request.destination().trim(),
                request.dateOfTravel(), pageable.getPageNumber(), pageable.getPageSize(), sortBy, sortDir);
    }

    public FareQuoteResponse quoteFare(BookingRequest request, AuthPrincipal principal) {
        verifyUserAccess(request.userId(), principal);
        ScheduleContextDto ctx = flightClient.getScheduleContext(request.flightId(), request.dateOfTravel());
        UserSummaryDto user = authClient.getUserById(request.userId());
        return computeFareQuote(ctx, user.customerCategory(), request.seatCategory(), request.noOfSeats());
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request, String idempotencyKey, AuthPrincipal principal) {
        verifyUserAccess(request.userId(), principal);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<Booking> existing = bookingRepository.findByIdempotencyKey(idempotencyKey.trim());
            if (existing.isPresent()) {
                return BookingResponse.from(existing.get());
            }
        }

        UserSummaryDto user = authClient.getUserById(request.userId());
        SeatReservationDto reservation = new SeatReservationDto(
                request.flightId(), request.dateOfTravel(), request.seatCategory().name(), request.noOfSeats());

        // Step 1: Atomically reserve seats in flight-service (PESSIMISTIC_WRITE)
        ScheduleContextDto ctx = flightClient.reserveSeats(reservation);

        try {
            FareQuoteResponse quote = computeFareQuote(
                    ctx, user.customerCategory(), request.seatCategory(), request.noOfSeats());

            Booking b = new Booking();
            b.setFlightId(ctx.flightId());
            b.setFlightName(ctx.flightName());
            b.setCarrierName(ctx.carrier().carrierName());
            b.setOrigin(ctx.origin());
            b.setDestination(ctx.destination());
            b.setUserId(user.userId());
            b.setNoOfSeats(request.noOfSeats());
            b.setSeatCategory(request.seatCategory());
            b.setDateOfTravel(ctx.dateOfTravel());
            b.setArrivalTime(ctx.arrivalTime());
            b.setDepartureTime(ctx.departureTime());
            b.setBookingStatus(BookingStatus.BOOKED);
            b.setBookingAmount(quote.finalTotalAmount());
            b.setPassengerNames(request.passengerNames());
            if (idempotencyKey != null && !idempotencyKey.isBlank()) {
                b.setIdempotencyKey(idempotencyKey.trim());
            }

            Booking saved = bookingRepository.save(b);
            notificationService.sendBookingConfirmation(
                    user.emailId(), saved.getBookingId(), ctx.flightName(), quote.finalTotalAmount());
            return BookingResponse.from(saved);
        } catch (RuntimeException ex) {
            // Saga compensation: release reserved seats if local booking persistence fails
            log.warn("Booking persistence failed after seat reservation; compensating flightId={}", request.flightId(), ex);
            try {
                flightClient.releaseSeats(reservation);
            } catch (Exception compEx) {
                log.error("Compensation failed for flightId={}", request.flightId(), compEx);
            }
            throw ex;
        }
    }

    @Transactional
    public BookingCancellationResponse cancelBooking(Long bookingId, AuthPrincipal principal) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        verifyUserAccess(booking.getUserId(), principal);

        if (booking.getBookingStatus() != BookingStatus.BOOKED) {
            throw new BusinessRuleException("Only active BOOKED reservations can be cancelled. Current status: " + booking.getBookingStatus());
        }

        ScheduleContextDto ctx = flightClient.getScheduleContext(booking.getFlightId(), booking.getDateOfTravel());
        double refundAmount = calculateRefundAmount(booking, ctx.carrier());

        flightClient.releaseSeats(new SeatReservationDto(
                booking.getFlightId(), booking.getDateOfTravel(),
                booking.getSeatCategory().name(), booking.getNoOfSeats()));

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setRefundAmount(refundAmount);
        bookingRepository.save(booking);

        UserSummaryDto user = authClient.getUserById(booking.getUserId());
        notificationService.sendBookingCancellation(user.emailId(), bookingId, refundAmount);

        return new BookingCancellationResponse(
                booking.getBookingId(), booking.getBookingStatus(), booking.getBookingAmount(), refundAmount);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getUpcomingBookings(Long userId, Pageable pageable) {
        return PageResponse.from(
                bookingRepository.findUpcomingBookings(userId, BookingStatus.BOOKED, LocalDate.now(), pageable)
                        .map(BookingResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getCompletedBookings(Long userId, Pageable pageable) {
        return PageResponse.from(
                bookingRepository.findCompletedBookings(userId, LocalDate.now(), pageable)
                        .map(BookingResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getCancelledBookings(Long userId, Pageable pageable) {
        return PageResponse.from(
                bookingRepository.findByUserIdAndBookingStatus(userId, BookingStatus.CANCELLED, pageable)
                        .map(BookingResponse::from));
    }

    private void verifyUserAccess(Long targetUserId, AuthPrincipal principal) {
        if (principal == null) return;
        if (!principal.isAdmin() && (principal.userId() == null || !principal.userId().equals(targetUserId))) {
            throw new AccessDeniedException("You do not have permission to act on behalf of another user");
        }
    }

    private FareQuoteResponse computeFareQuote(
            ScheduleContextDto ctx, String customerCategory, SeatCategory seatCategory, int noOfSeats) {
        List<String> appliedDiscounts = new ArrayList<>();
        double classMultiplier = switch (seatCategory) {
            case ECONOMY -> 1.0;
            case BUSINESS -> 2.0;
            case EXECUTIVE -> 5.0;
        };

        double grossTotal = Math.round(noOfSeats * ctx.airFare() * classMultiplier * 100.0) / 100.0;
        ScheduleContextDto.CarrierDto c = ctx.carrier();

        double membershipPct = 0.0;
        if (customerCategory != null) {
            membershipPct = switch (customerCategory.toUpperCase()) {
                case "SILVER" -> c.silverUserDiscount();
                case "GOLD" -> c.goldUserDiscount();
                case "PLATINUM" -> c.platinumUserDiscount();
                default -> 0.0;
            };
            if (membershipPct > 0) appliedDiscounts.add(customerCategory + " Tier (" + membershipPct + "%)");
        }
        double afterMembership = ctx.airFare() * (1.0 - membershipPct / 100.0);

        long daysInAdvance = ChronoUnit.DAYS.between(LocalDate.now(), ctx.dateOfTravel());
        double advancePct = 0.0;
        if (daysInAdvance >= 90) {
            advancePct = c.discountPercentageNinetyDaysAdvanceBooking();
            if (advancePct > 0) appliedDiscounts.add("90+ Days Advance (" + advancePct + "%)");
        } else if (daysInAdvance >= 60) {
            advancePct = c.discountPercentageSixtyDaysAdvanceBooking();
            if (advancePct > 0) appliedDiscounts.add("60+ Days Advance (" + advancePct + "%)");
        } else if (daysInAdvance >= 30) {
            advancePct = c.discountPercentageThirtyDaysAdvanceBooking();
            if (advancePct > 0) appliedDiscounts.add("30+ Days Advance (" + advancePct + "%)");
        }
        double afterAdvance = afterMembership * (1.0 - advancePct / 100.0);

        if (noOfSeats >= 10 && c.bulkBookingDiscount() > 0) {
            appliedDiscounts.add("Bulk 10+ Seats (" + c.bulkBookingDiscount() + "%)");
            afterAdvance *= (1.0 - c.bulkBookingDiscount() / 100.0);
        }

        double finalTotal = Math.round(noOfSeats * afterAdvance * classMultiplier * 100.0) / 100.0;
        double totalDiscount = Math.max(0.0, Math.round((grossTotal - finalTotal) * 100.0) / 100.0);

        return new FareQuoteResponse(ctx.airFare(), classMultiplier, grossTotal, totalDiscount, finalTotal, appliedDiscounts);
    }

    private double calculateRefundAmount(Booking booking, ScheduleContextDto.CarrierDto c) {
        long daysUntilTravel = ChronoUnit.DAYS.between(LocalDate.now(), booking.getDateOfTravel());
        double deductionPct;
        if (daysUntilTravel > 20) {
            deductionPct = c.refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate();
        } else if (daysUntilTravel > 10) {
            deductionPct = c.refundPercentageForTicketCancellation10DaysBeforeTravelDate();
        } else if (daysUntilTravel > 2) {
            deductionPct = c.refundPercentageForTicketCancellation2DaysBeforeTravelDate();
        } else {
            return 0.0;
        }
        double refund = booking.getBookingAmount() * (1.0 - deductionPct / 100.0);
        return Math.max(0.0, Math.round(refund * 100.0) / 100.0);
    }
}
