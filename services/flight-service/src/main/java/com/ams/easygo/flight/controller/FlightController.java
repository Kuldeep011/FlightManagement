package com.ams.easygo.flight.controller;

import com.ams.easygo.flight.dto.FlightRequest;
import com.ams.easygo.flight.dto.FlightResponse;
import com.ams.easygo.flight.dto.common.ApiResponse;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.dto.common.PaginationUtil;
import com.ams.easygo.flight.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FlightResponse>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "flightId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(flightService.getFlights(PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/{flightId}")
    public ResponseEntity<ApiResponse<FlightResponse>> get(@PathVariable Long flightId) {
        return ResponseEntity.ok(ApiResponse.ok(flightService.getFlightById(flightId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FlightResponse>> create(@Valid @RequestBody FlightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Flight created successfully", flightService.createFlight(request)));
    }

    @PutMapping("/{flightId}")
    public ResponseEntity<ApiResponse<FlightResponse>> update(
            @PathVariable Long flightId, @Valid @RequestBody FlightRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Flight updated successfully", flightService.updateFlight(flightId, request)));
    }

    @DeleteMapping("/{flightId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long flightId) {
        flightService.deleteFlight(flightId);
        return ResponseEntity.ok(ApiResponse.message("Flight deleted successfully"));
    }
}
