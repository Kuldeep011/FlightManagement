package com.ams.easygo.booking.controller;

import com.ams.easygo.booking.dto.*;
import com.ams.easygo.booking.dto.common.ApiResponse;
import com.ams.easygo.booking.dto.common.PageResponse;
import com.ams.easygo.booking.dto.common.PaginationUtil;
import com.ams.easygo.booking.security.AuthPrincipal;
import com.ams.easygo.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/search")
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
    public ResponseEntity<ApiResponse<FareQuoteResponse>> quoteFare(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal AuthPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(bookingService.quoteFare(request, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal AuthPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Booking created successfully",
                        bookingService.createBooking(request, idempotencyKey, principal)));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<BookingCancellationResponse>> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal AuthPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Booking cancelled successfully", bookingService.cancelBooking(bookingId, principal)));
    }

    @GetMapping("/history/upcoming/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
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
