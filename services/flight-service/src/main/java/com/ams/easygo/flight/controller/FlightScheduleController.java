package com.ams.easygo.flight.controller;

import com.ams.easygo.flight.dto.FlightScheduleRequest;
import com.ams.easygo.flight.dto.FlightScheduleResponse;
import com.ams.easygo.flight.dto.common.ApiResponse;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.dto.common.PaginationUtil;
import com.ams.easygo.flight.service.FlightScheduleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/schedules")
public class FlightScheduleController {

    private final FlightScheduleService scheduleService;

    public FlightScheduleController(FlightScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FlightScheduleResponse>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateOfTravel") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(scheduleService.getSchedules(PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/{scheduleId}")
    public ResponseEntity<ApiResponse<FlightScheduleResponse>> get(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(ApiResponse.ok(scheduleService.getScheduleById(scheduleId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FlightScheduleResponse>> create(@Valid @RequestBody FlightScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Flight scheduled successfully", scheduleService.createSchedule(request)));
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<ApiResponse<Map<String, Double>>> delete(@PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(ApiResponse.ok("Flight schedule deleted", Map.of("totalRefund", 0.0, "compensation", 0.0, "totalLoss", 0.0)));
    }
}
