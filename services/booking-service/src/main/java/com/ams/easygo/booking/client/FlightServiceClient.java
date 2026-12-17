package com.ams.easygo.booking.client;

import com.ams.easygo.booking.dto.AvailableFlightResponse;
import com.ams.easygo.booking.dto.ScheduleContextDto;
import com.ams.easygo.booking.dto.SeatReservationDto;
import com.ams.easygo.booking.dto.common.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@FeignClient(name = "flight-service")
public interface FlightServiceClient {

    @GetMapping("/internal/flights/search")
    PageResponse<AvailableFlightResponse> searchFlights(
            @RequestParam("origin") String origin,
            @RequestParam("destination") String destination,
            @RequestParam("dateOfTravel") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfTravel,
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestParam("sortBy") String sortBy,
            @RequestParam("sortDir") String sortDir);

    @GetMapping("/internal/schedules/context")
    ScheduleContextDto getScheduleContext(
            @RequestParam("flightId") Long flightId,
            @RequestParam("dateOfTravel") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfTravel);

    @PostMapping("/internal/schedules/reserve")
    ScheduleContextDto reserveSeats(@RequestBody SeatReservationDto request);

    @PostMapping("/internal/schedules/release")
    void releaseSeats(@RequestBody SeatReservationDto request);
}
