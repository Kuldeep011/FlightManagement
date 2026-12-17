package com.ams.easygo.dto.schedule;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlightScheduleRequest(
    @NotNull(message = "Flight ID is required")
    @Positive(message = "Flight ID must be positive")
    Long flightId,

    @NotNull(message = "Date of travel is required")
    @FutureOrPresent(message = "Date of travel cannot be in the past")
    LocalDate dateOfTravel,

    @NotNull(message = "Arrival time is required")
    LocalTime arrivalTime,

    @NotNull(message = "Departure time is required")
    LocalTime departureTime
) {}
