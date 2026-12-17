package com.ams.easygo.flight.controller;

import com.ams.easygo.flight.dto.AvailableFlightResponse;
import com.ams.easygo.flight.dto.ScheduleContextResponse;
import com.ams.easygo.flight.dto.SeatReservationRequest;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.dto.common.PaginationUtil;
import com.ams.easygo.flight.service.FlightScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/internal")
public class InternalFlightController {

    private final FlightScheduleService scheduleService;

    public InternalFlightController(FlightScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/flights/search")
    public PageResponse<AvailableFlightResponse> search(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfTravel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "departureTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return scheduleService.searchAvailableFlights(origin, destination, dateOfTravel, PaginationUtil.of(page, size, sortBy, sortDir));
    }

    @GetMapping("/schedules/context")
    public ScheduleContextResponse getContext(
            @RequestParam Long flightId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfTravel) {
        return scheduleService.getScheduleContext(flightId, dateOfTravel);
    }

    @PostMapping("/schedules/reserve")
    public ScheduleContextResponse reserveSeats(@RequestBody SeatReservationRequest request) {
        return scheduleService.reserveSeats(request);
    }

    @PostMapping("/schedules/release")
    public void releaseSeats(@RequestBody SeatReservationRequest request) {
        scheduleService.releaseSeats(request);
    }
}
