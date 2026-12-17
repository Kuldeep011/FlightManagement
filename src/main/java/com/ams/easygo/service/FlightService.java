package com.ams.easygo.service;

import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.dto.flight.FlightRequest;
import com.ams.easygo.dto.flight.FlightResponse;
import com.ams.easygo.entity.Carrier;
import com.ams.easygo.entity.Flight;
import com.ams.easygo.entity.enums.BookingStatus;
import com.ams.easygo.exception.BusinessRuleException;
import com.ams.easygo.exception.ResourceNotFoundException;
import com.ams.easygo.repository.BookingRepository;
import com.ams.easygo.repository.CarrierRepository;
import com.ams.easygo.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlightService {

    private static final Logger log = LoggerFactory.getLogger(FlightService.class);

    private final FlightRepository flightRepository;
    private final CarrierRepository carrierRepository;
    private final BookingRepository bookingRepository;

    public FlightService(
            FlightRepository flightRepository,
            CarrierRepository carrierRepository,
            BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.carrierRepository = carrierRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<FlightResponse> getFlights(Pageable pageable) {
        return PageResponse.from(flightRepository.findAll(pageable).map(FlightResponse::from));
    }

    @Transactional(readOnly = true)
    public FlightResponse getFlightById(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + flightId));
        return FlightResponse.from(flight);
    }

    @Transactional
    public FlightResponse createFlight(FlightRequest request) {
        Carrier carrier = findCarrierOrThrow(request.carrierId());
        Flight flight = new Flight();
        applyRequest(flight, request, carrier);
        Flight saved = flightRepository.save(flight);
        log.info("Created flight id={} name={}", saved.getFlightId(), saved.getFlightName());
        return FlightResponse.from(saved);
    }

    @Transactional
    public FlightResponse updateFlight(Long flightId, FlightRequest request) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + flightId));
        Carrier carrier = findCarrierOrThrow(request.carrierId());
        applyRequest(flight, request, carrier);
        Flight updated = flightRepository.save(flight);
        log.info("Updated flight id={}", updated.getFlightId());
        return FlightResponse.from(updated);
    }

    @Transactional
    public void deleteFlight(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + flightId));
        if (bookingRepository.existsByFlightFlightIdAndBookingStatus(flightId, BookingStatus.BOOKED)) {
            throw new BusinessRuleException("Cannot delete flight " + flightId + " with active bookings");
        }
        flightRepository.delete(flight);
        log.info("Deleted flight id={}", flightId);
    }

    private Carrier findCarrierOrThrow(Long carrierId) {
        return carrierRepository.findById(carrierId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrier not found with id: " + carrierId));
    }

    private void applyRequest(Flight flight, FlightRequest req, Carrier carrier) {
        flight.setFlightName(req.flightName().trim());
        flight.setCarrier(carrier);
        flight.setOrigin(req.origin().trim().toUpperCase());
        flight.setDestination(req.destination().trim().toUpperCase());
        flight.setAirFare(req.airFare());
        flight.setSeatCapacityEconomyClass(req.seatCapacityEconomyClass());
        flight.setSeatCapacityBusinessClass(req.seatCapacityBusinessClass());
        flight.setSeatCapacityExecutiveClass(req.seatCapacityExecutiveClass());
    }
}
