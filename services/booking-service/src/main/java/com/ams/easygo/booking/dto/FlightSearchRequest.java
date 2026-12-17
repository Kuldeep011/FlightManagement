package com.ams.easygo.booking.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record FlightSearchRequest(
    @NotBlank String origin,
    @NotBlank String destination,
    @NotNull LocalDate dateOfTravel
) {
    @AssertTrue(message = "Origin and destination must be different")
    public boolean isOriginDifferentFromDestination() {
        if (origin == null || destination == null) return true;
        return !origin.trim().equalsIgnoreCase(destination.trim());
    }
}
