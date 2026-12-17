package com.ams.easygo.service;

import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.dto.schedule.FlightScheduleRequest;
import com.ams.easygo.dto.schedule.FlightScheduleResponse;
import com.ams.easygo.dto.schedule.ScheduleCancellationLossResponse;
import com.ams.easygo.entity.Booking;
import com.ams.easygo.entity.Flight;
import com.ams.easygo.entity.FlightSchedule;
import com.ams.easygo.entity.enums.BookingStatus;
import com.ams.easygo.exception.DuplicateResourceException;
import com.ams.easygo.exception.ResourceNotFoundException;
import com.ams.easygo.repository.BookingRepository;
import com.ams.easygo.repository.FlightRepository;
import com.ams.easygo.repository.FlightScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class FlightScheduleService {

    private static final Logger log = LoggerFactory.getLogger(FlightScheduleService.class);

    private final FlightScheduleRepository scheduleRepository;
    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;

    public FlightScheduleService(
            FlightScheduleRepository scheduleRepository,
            FlightRepository flightRepository,
            BookingRepository bookingRepository) {
        this.scheduleRepository = scheduleRepository;
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<FlightScheduleResponse> getSchedules(Pageable pageable) {
        return PageResponse.from(scheduleRepository.findAll(pageable).map(FlightScheduleResponse::from));
    }

    @Transactional(readOnly = true)
    public FlightScheduleResponse getScheduleById(Long scheduleId) {
        FlightSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight schedule not found with id: " + scheduleId));
        return FlightScheduleResponse.from(schedule);
    }

    @Transactional
    public FlightScheduleResponse createSchedule(FlightScheduleRequest request) {
        Flight flight = flightRepository.findById(request.flightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + request.flightId()));

        if (scheduleRepository.existsByFlightFlightIdAndDateOfTravel(request.flightId(), request.dateOfTravel())) {
            throw new DuplicateResourceException(
                    "Flight " + request.flightId() + " is already scheduled for " + request.dateOfTravel());
        }

        FlightSchedule schedule = new FlightSchedule();
        schedule.setFlight(flight);
        schedule.setDateOfTravel(request.dateOfTravel());
        schedule.setArrivalTime(request.arrivalTime());
        schedule.setDepartureTime(request.departureTime());

        FlightSchedule saved = scheduleRepository.save(schedule);
        log.info("Scheduled flightId={} on {}", request.flightId(), request.dateOfTravel());
        return FlightScheduleResponse.from(saved);
    }

    @Transactional
    public ScheduleCancellationLossResponse deleteSchedule(Long scheduleId) {
        FlightSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight schedule not found with id: " + scheduleId));

        List<Booking> activeBookings = bookingRepository.findByFlightFlightIdAndDateOfTravelAndBookingStatus(
                schedule.getFlight().getFlightId(),
                schedule.getDateOfTravel(),
                BookingStatus.BOOKED);

        long daysToTravel = ChronoUnit.DAYS.between(LocalDate.now(), schedule.getDateOfTravel());
        double totalRefund = 0.0;
        double compensation = 0.0;

        for (Booking booking : activeBookings) {
            double amount = booking.getBookingAmount();
            totalRefund += amount;
            double comp = (daysToTravel <= 7) ? amount * 0.10 : 0.0;
            compensation += comp;
            booking.setBookingStatus(BookingStatus.CANCELLED);
            booking.setRefundAmount(amount + comp);
        }

        if (!activeBookings.isEmpty()) {
            bookingRepository.saveAll(activeBookings);
        }

        scheduleRepository.delete(schedule);
        double totalLoss = totalRefund + compensation;
        log.info("Deleted schedule id={}, cancelled {} bookings, totalLoss={}",
                scheduleId, activeBookings.size(), totalLoss);

        return new ScheduleCancellationLossResponse(totalRefund, compensation, totalLoss);
    }
}
