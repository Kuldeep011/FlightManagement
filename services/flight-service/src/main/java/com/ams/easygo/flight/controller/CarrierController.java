package com.ams.easygo.flight.controller;

import com.ams.easygo.flight.dto.CarrierRequest;
import com.ams.easygo.flight.dto.CarrierResponse;
import com.ams.easygo.flight.dto.common.ApiResponse;
import com.ams.easygo.flight.dto.common.PageResponse;
import com.ams.easygo.flight.dto.common.PaginationUtil;
import com.ams.easygo.flight.service.CarrierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carriers")
public class CarrierController {

    private final CarrierService carrierService;

    public CarrierController(CarrierService carrierService) {
        this.carrierService = carrierService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CarrierResponse>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "carrierId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(carrierService.getCarriers(PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/{carrierId}")
    public ResponseEntity<ApiResponse<CarrierResponse>> get(@PathVariable Long carrierId) {
        return ResponseEntity.ok(ApiResponse.ok(carrierService.getCarrierById(carrierId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CarrierResponse>> create(@Valid @RequestBody CarrierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Carrier created successfully", carrierService.createCarrier(request)));
    }

    @PutMapping("/{carrierId}")
    public ResponseEntity<ApiResponse<CarrierResponse>> update(
            @PathVariable Long carrierId, @Valid @RequestBody CarrierRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Carrier updated successfully", carrierService.updateCarrier(carrierId, request)));
    }

    @DeleteMapping("/{carrierId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long carrierId) {
        carrierService.deleteCarrier(carrierId);
        return ResponseEntity.ok(ApiResponse.message("Carrier deleted successfully"));
    }
}
