package com.ams.easygo.flight.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlightScheduleRequest(
    @NotNull @Positive Long flightId,
    @NotNull @FutureOrPresent LocalDate dateOfTravel,
    @NotNull LocalTime arrivalTime,
    @NotNull LocalTime departureTime
) {}
