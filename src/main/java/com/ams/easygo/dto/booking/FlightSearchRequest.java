package com.ams.easygo.dto.booking;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record FlightSearchRequest(
    @NotBlank(message = "Origin is required")
    String origin,

    @NotBlank(message = "Destination is required")
    String destination,

    @NotNull(message = "Date of travel is required")
    LocalDate dateOfTravel
) {
    @AssertTrue(message = "Origin and destination must be different")
    public boolean isOriginDifferentFromDestination() {
        if (origin == null || destination == null) return true;
        return !origin.trim().equalsIgnoreCase(destination.trim());
    }
}
