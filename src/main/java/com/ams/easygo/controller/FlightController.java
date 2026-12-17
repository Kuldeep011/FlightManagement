package com.ams.easygo.controller;

import com.ams.easygo.dto.common.ApiResponse;
import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.dto.flight.FlightRequest;
import com.ams.easygo.dto.flight.FlightResponse;
import com.ams.easygo.service.FlightService;
import com.ams.easygo.util.PaginationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/flights")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Flights (Admin)", description = "Flight management")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    @Operation(summary = "List flights with pagination")
    public ResponseEntity<ApiResponse<PageResponse<FlightResponse>>> listFlights(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "flightId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                flightService.getFlights(PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/{flightId}")
    @Operation(summary = "Get flight by ID")
    public ResponseEntity<ApiResponse<FlightResponse>> getFlight(@PathVariable Long flightId) {
        return ResponseEntity.ok(ApiResponse.ok(flightService.getFlightById(flightId)));
    }

    @PostMapping
    @Operation(summary = "Create a new flight")
    public ResponseEntity<ApiResponse<FlightResponse>> createFlight(
            @Valid @RequestBody FlightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Flight created successfully", flightService.createFlight(request)));
    }

    @PutMapping("/{flightId}")
    @Operation(summary = "Update an existing flight")
    public ResponseEntity<ApiResponse<FlightResponse>> updateFlight(
            @PathVariable Long flightId,
            @Valid @RequestBody FlightRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Flight updated successfully", flightService.updateFlight(flightId, request)));
    }

    @DeleteMapping("/{flightId}")
    @Operation(summary = "Delete a flight")
    public ResponseEntity<ApiResponse<Void>> deleteFlight(@PathVariable Long flightId) {
        flightService.deleteFlight(flightId);
        return ResponseEntity.ok(ApiResponse.message("Flight deleted successfully"));
    }
}
