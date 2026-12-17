package com.ams.easygo.flight.service;

import com.ams.easygo.flight.dto.FlightRequest;
import com.ams.easygo.flight.dto.FlightResponse;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.entity.Carrier;
import com.ams.easygo.flight.entity.Flight;
import com.ams.easygo.flight.exception.ResourceNotFoundException;
import com.ams.easygo.flight.repository.CarrierRepository;
import com.ams.easygo.flight.repository.FlightRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final CarrierRepository carrierRepository;

    public FlightService(FlightRepository flightRepository, CarrierRepository carrierRepository) {
        this.flightRepository = flightRepository;
        this.carrierRepository = carrierRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<FlightResponse> getFlights(Pageable pageable) {
        return PageResponse.from(flightRepository.findAll(pageable).map(FlightResponse::from));
    }

    @Transactional(readOnly = true)
    public FlightResponse getFlightById(Long id) {
        Flight f = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
        return FlightResponse.from(f);
    }

    @Transactional
    public FlightResponse createFlight(FlightRequest req) {
        Carrier carrier = carrierRepository.findById(req.carrierId())
                .orElseThrow(() -> new ResourceNotFoundException("Carrier not found with id: " + req.carrierId()));
        Flight f = new Flight();
        apply(f, req, carrier);
        return FlightResponse.from(flightRepository.save(f));
    }

    @Transactional
    public FlightResponse updateFlight(Long id, FlightRequest req) {
        Flight f = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
        Carrier carrier = carrierRepository.findById(req.carrierId())
                .orElseThrow(() -> new ResourceNotFoundException("Carrier not found with id: " + req.carrierId()));
        apply(f, req, carrier);
        return FlightResponse.from(flightRepository.save(f));
    }

    @Transactional
    public void deleteFlight(Long id) {
        Flight f = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
        flightRepository.delete(f);
    }

    private void apply(Flight f, FlightRequest req, Carrier carrier) {
        f.setFlightName(req.flightName().trim());
        f.setCarrier(carrier);
        f.setOrigin(req.origin().trim().toUpperCase());
        f.setDestination(req.destination().trim().toUpperCase());
        f.setAirFare(req.airFare());
        f.setSeatCapacityEconomyClass(req.seatCapacityEconomyClass());
        f.setSeatCapacityBusinessClass(req.seatCapacityBusinessClass());
        f.setSeatCapacityExecutiveClass(req.seatCapacityExecutiveClass());
    }
}
