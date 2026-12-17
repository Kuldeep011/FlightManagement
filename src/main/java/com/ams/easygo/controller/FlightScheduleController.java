package com.ams.easygo.controller;

import com.ams.easygo.dto.common.ApiResponse;
import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.dto.schedule.FlightScheduleRequest;
import com.ams.easygo.dto.schedule.FlightScheduleResponse;
import com.ams.easygo.dto.schedule.ScheduleCancellationLossResponse;
import com.ams.easygo.service.FlightScheduleService;
import com.ams.easygo.util.PaginationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/schedules")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Flight Schedules (Admin)", description = "Flight schedule management")
public class FlightScheduleController {

    private final FlightScheduleService scheduleService;

    public FlightScheduleController(FlightScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    @Operation(summary = "List flight schedules with pagination")
    public ResponseEntity<ApiResponse<PageResponse<FlightScheduleResponse>>> listSchedules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateOfTravel") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                scheduleService.getSchedules(PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/{scheduleId}")
    @Operation(summary = "Get flight schedule by ID")
    public ResponseEntity<ApiResponse<FlightScheduleResponse>> getSchedule(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(ApiResponse.ok(scheduleService.getScheduleById(scheduleId)));
    }

    @PostMapping
    @Operation(summary = "Schedule a flight for a travel date")
    public ResponseEntity<ApiResponse<FlightScheduleResponse>> createSchedule(
            @Valid @RequestBody FlightScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Flight scheduled successfully", scheduleService.createSchedule(request)));
    }

    @DeleteMapping("/{scheduleId}")
    @Operation(summary = "Cancel/delete a flight schedule and compute refund/compensation loss")
    public ResponseEntity<ApiResponse<ScheduleCancellationLossResponse>> deleteSchedule(
            @PathVariable Long scheduleId) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Flight schedule deleted successfully", scheduleService.deleteSchedule(scheduleId)));
    }
}
