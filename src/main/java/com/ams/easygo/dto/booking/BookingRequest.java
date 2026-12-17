package com.ams.easygo.dto.booking;

import com.ams.easygo.entity.enums.SeatCategory;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record BookingRequest(
    @NotNull(message = "Flight ID is required")
    @Positive(message = "Flight ID must be positive")
    Long flightId,

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    Long userId,

    @Min(value = 1, message = "At least 1 seat must be booked")
    @Max(value = 20, message = "Cannot book more than 20 seats in a single reservation")
    int noOfSeats,

    @NotNull(message = "Seat category is required")
    SeatCategory seatCategory,

    @NotNull(message = "Date of travel is required")
    @FutureOrPresent(message = "Date of travel cannot be in the past")
    LocalDate dateOfTravel,

    @Size(max = 500, message = "Passenger names must not exceed 500 characters")
    String passengerNames
) {
    public BookingRequest(Long flightId, Long userId, int noOfSeats, SeatCategory seatCategory, LocalDate dateOfTravel) {
        this(flightId, userId, noOfSeats, seatCategory, dateOfTravel, null);
    }
}
