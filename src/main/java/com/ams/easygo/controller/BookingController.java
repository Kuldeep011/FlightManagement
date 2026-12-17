package com.ams.easygo.controller;

import com.ams.easygo.dto.booking.*;
import com.ams.easygo.dto.common.ApiResponse;
import com.ams.easygo.dto.common.PageResponse;
import com.ams.easygo.security.UserPrincipal;
import com.ams.easygo.service.BookingService;
import com.ams.easygo.util.PaginationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Bookings & Search", description = "Flight search, fare quote, ticket booking, cancellation, and booking history")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/search")
    @Operation(summary = "Search available scheduled flights with pagination")
    public ResponseEntity<ApiResponse<PageResponse<AvailableFlightResponse>>> searchFlights(
            @Valid @RequestBody FlightSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "departureTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                bookingService.searchAvailableFlights(request, PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @PostMapping("/quote")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get a live fare quote with applicable loyalty, advance, and bulk discounts")
    public ResponseEntity<ApiResponse<FareQuoteResponse>> quoteFare(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(bookingService.quoteFare(request, principal)));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a flight booking (supports Idempotency-Key header)")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(
                        "Booking created successfully",
                        bookingService.createBooking(request, idempotencyKey, principal)));
    }

    @PostMapping("/{bookingId}/cancel")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cancel a booking and calculate refund")
    public ResponseEntity<ApiResponse<BookingCancellationResponse>> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Booking cancelled successfully", bookingService.cancelBooking(bookingId, principal)));
    }

    @GetMapping("/history/upcoming/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get upcoming bookings for a user with pagination")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getUpcomingBookings(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateOfTravel") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                bookingService.getUpcomingBookings(userId, PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/history/completed/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get completed bookings for a user with pagination")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getCompletedBookings(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateOfTravel") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                bookingService.getCompletedBookings(userId, PaginationUtil.of(page, size, sortBy, sortDir))));
    }

    @GetMapping("/history/cancelled/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get cancelled bookings for a user with pagination")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getCancelledBookings(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateOfTravel") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.ok(
                bookingService.getCancelledBookings(userId, PaginationUtil.of(page, size, sortBy, sortDir))));
    }
}
