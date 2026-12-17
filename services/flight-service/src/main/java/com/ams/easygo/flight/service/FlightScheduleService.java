package com.ams.easygo.flight.service;

import com.ams.easygo.flight.dto.*;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.entity.Flight;
import com.ams.easygo.flight.entity.FlightSchedule;
import com.ams.easygo.flight.exception.DuplicateResourceException;
import com.ams.easygo.flight.exception.InsufficientSeatsException;
import com.ams.easygo.flight.exception.ResourceNotFoundException;
import com.ams.easygo.flight.repository.FlightRepository;
import com.ams.easygo.flight.repository.FlightScheduleRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class FlightScheduleService {

    private final FlightScheduleRepository scheduleRepository;
    private final FlightRepository flightRepository;

    public FlightScheduleService(FlightScheduleRepository scheduleRepository, FlightRepository flightRepository) {
        this.scheduleRepository = scheduleRepository;
        this.flightRepository = flightRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<FlightScheduleResponse> getSchedules(Pageable pageable) {
        return PageResponse.from(scheduleRepository.findAll(pageable).map(FlightScheduleResponse::from));
    }

    @Transactional(readOnly = true)
    public FlightScheduleResponse getScheduleById(Long id) {
        FlightSchedule fs = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight schedule not found with id: " + id));
        return FlightScheduleResponse.from(fs);
    }

    @Transactional
    public FlightScheduleResponse createSchedule(FlightScheduleRequest req) {
        Flight flight = flightRepository.findById(req.flightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + req.flightId()));
        if (scheduleRepository.existsByFlightFlightIdAndDateOfTravel(req.flightId(), req.dateOfTravel())) {
            throw new DuplicateResourceException("Flight " + req.flightId() + " already scheduled on " + req.dateOfTravel());
        }
        FlightSchedule fs = new FlightSchedule();
        fs.setFlight(flight);
        fs.setDateOfTravel(req.dateOfTravel());
        fs.setArrivalTime(req.arrivalTime());
        fs.setDepartureTime(req.departureTime());
        return FlightScheduleResponse.from(scheduleRepository.save(fs));
    }

    @Transactional
    public FlightScheduleResponse deleteSchedule(Long id) {
        FlightSchedule fs = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight schedule not found with id: " + id));
        FlightScheduleResponse snapshot = FlightScheduleResponse.from(fs);
        scheduleRepository.delete(fs);
        return snapshot;
    }

    @Transactional(readOnly = true)
    public PageResponse<AvailableFlightResponse> searchAvailableFlights(
            String origin, String destination, LocalDate dateOfTravel, Pageable pageable) {
        return PageResponse.from(
                scheduleRepository.searchAvailableFlights(origin.trim(), destination.trim(), dateOfTravel, pageable)
                        .map(AvailableFlightResponse::from));
    }

    @Transactional(readOnly = true)
    public ScheduleContextResponse getScheduleContext(Long flightId, LocalDate dateOfTravel) {
        FlightSchedule fs = scheduleRepository.findWithDetailsByFlightIdAndDateOfTravel(flightId, dateOfTravel)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No flight schedule found for flight " + flightId + " on " + dateOfTravel));
        return ScheduleContextResponse.from(fs);
    }

    @Transactional
    public ScheduleContextResponse reserveSeats(SeatReservationRequest req) {
        FlightSchedule fs = scheduleRepository.findForUpdateByFlightIdAndDateOfTravel(req.flightId(), req.dateOfTravel())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No flight schedule found for flight " + req.flightId() + " on " + req.dateOfTravel()));

        Flight f = fs.getFlight();
        String cat = req.seatCategory().toUpperCase();
        int available = switch (cat) {
            case "ECONOMY" -> f.getSeatCapacityEconomyClass() - fs.getEconomyClassBookedCount();
            case "BUSINESS" -> f.getSeatCapacityBusinessClass() - fs.getBusinessClassBookedCount();
            case "EXECUTIVE" -> f.getSeatCapacityExecutiveClass() - fs.getExecutiveClassBookedCount();
            default -> throw new IllegalArgumentException("Invalid seat category: " + req.seatCategory());
        };

        if (available < req.seats()) {
            throw new InsufficientSeatsException(
                    "Insufficient " + cat + " seats available. Requested: " + req.seats() + ", Available: " + Math.max(0, available));
        }

        switch (cat) {
            case "ECONOMY" -> fs.setEconomyClassBookedCount(fs.getEconomyClassBookedCount() + req.seats());
            case "BUSINESS" -> fs.setBusinessClassBookedCount(fs.getBusinessClassBookedCount() + req.seats());
            case "EXECUTIVE" -> fs.setExecutiveClassBookedCount(fs.getExecutiveClassBookedCount() + req.seats());
        }
        return ScheduleContextResponse.from(scheduleRepository.save(fs));
    }

    @Transactional
    public void releaseSeats(SeatReservationRequest req) {
        scheduleRepository.findForUpdateByFlightIdAndDateOfTravel(req.flightId(), req.dateOfTravel())
                .ifPresent(fs -> {
                    switch (req.seatCategory().toUpperCase()) {
                        case "ECONOMY" -> fs.setEconomyClassBookedCount(Math.max(0, fs.getEconomyClassBookedCount() - req.seats()));
                        case "BUSINESS" -> fs.setBusinessClassBookedCount(Math.max(0, fs.getBusinessClassBookedCount() - req.seats()));
                        case "EXECUTIVE" -> fs.setExecutiveClassBookedCount(Math.max(0, fs.getExecutiveClassBookedCount() - req.seats()));
                    }
                    scheduleRepository.save(fs);
                });
    }
}
