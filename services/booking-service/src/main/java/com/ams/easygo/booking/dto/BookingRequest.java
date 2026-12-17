package com.ams.easygo.booking.dto;

import com.ams.easygo.booking.entity.enums.SeatCategory;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record BookingRequest(
    @NotNull @Positive Long flightId,
    @NotNull @Positive Long userId,
    @Min(1) @Max(20) int noOfSeats,
    @NotNull SeatCategory seatCategory,
    @NotNull @FutureOrPresent LocalDate dateOfTravel,
    @Size(max = 500) String passengerNames
) {
    public BookingRequest(Long flightId, Long userId, int noOfSeats, SeatCategory seatCategory, LocalDate dateOfTravel) {
        this(flightId, userId, noOfSeats, seatCategory, dateOfTravel, null);
    }
}
