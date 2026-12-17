package com.ams.easygo.controller;

import com.ams.easygo.dto.carrier.CarrierRequest;
import com.ams.easygo.dto.carrier.CarrierResponse;
import com.ams.easygo.dto.common.ApiResponse;
import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.service.CarrierService;
import com.ams.easygo.util.PaginationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carriers")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Carriers (Admin)", description = "Airline carrier management")
public class CarrierController {

    private final CarrierService carrierService;

    public CarrierController(CarrierService carrierService) {
        this.carrierService = carrierService;
    }

    @GetMapping
    @Operation(summary = "List carriers with pagination")
    public ResponseEntity<ApiResponse<PageResponse<CarrierResponse>>> listCarriers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "carrierId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                carrierService.getCarriers(PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/{carrierId}")
    @Operation(summary = "Get carrier by ID")
    public ResponseEntity<ApiResponse<CarrierResponse>> getCarrier(@PathVariable Long carrierId) {
        return ResponseEntity.ok(ApiResponse.ok(carrierService.getCarrierById(carrierId)));
    }

    @PostMapping
    @Operation(summary = "Create a new carrier")
    public ResponseEntity<ApiResponse<CarrierResponse>> createCarrier(
            @Valid @RequestBody CarrierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Carrier created successfully", carrierService.createCarrier(request)));
    }

    @PutMapping("/{carrierId}")
    @Operation(summary = "Update an existing carrier")
    public ResponseEntity<ApiResponse<CarrierResponse>> updateCarrier(
            @PathVariable Long carrierId,
            @Valid @RequestBody CarrierRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Carrier updated successfully", carrierService.updateCarrier(carrierId, request)));
    }

    @DeleteMapping("/{carrierId}")
    @Operation(summary = "Delete a carrier")
    public ResponseEntity<ApiResponse<Void>> deleteCarrier(@PathVariable Long carrierId) {
        carrierService.deleteCarrier(carrierId);
        return ResponseEntity.ok(ApiResponse.message("Carrier deleted successfully"));
    }
}
