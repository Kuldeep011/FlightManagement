package com.ams.easygo.dto.booking;

import com.ams.easygo.entity.enums.SeatCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record BookingRequest(
    @NotNull(message = "Flight ID is required")
    @Positive(message = "Flight ID must be positive")
    Long flightId,

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    Long userId,

    @Min(value = 1, message = "At least 1 seat must be booked")
    int noOfSeats,

    @NotNull(message = "Seat category is required")
    SeatCategory seatCategory,

    @NotNull(message = "Date of travel is required")
    LocalDate dateOfTravel
) {}
