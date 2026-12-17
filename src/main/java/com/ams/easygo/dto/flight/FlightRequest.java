package com.ams.easygo.dto.flight;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FlightRequest(
    @NotBlank(message = "Flight name is required")
    String flightName,

    @NotNull(message = "Carrier ID is required")
    @Positive(message = "Carrier ID must be positive")
    Long carrierId,

    @NotBlank(message = "Origin is required")
    String origin,

    @NotBlank(message = "Destination is required")
    String destination,

    @Positive(message = "Airfare must be positive")
    double airFare,

    @Min(value = 0, message = "Economy seat capacity cannot be negative")
    int seatCapacityEconomyClass,

    @Min(value = 0, message = "Business seat capacity cannot be negative")
    int seatCapacityBusinessClass,

    @Min(value = 0, message = "Executive seat capacity cannot be negative")
    int seatCapacityExecutiveClass
) {
    @AssertTrue(message = "Origin and destination must be different")
    public boolean isOriginDifferentFromDestination() {
        if (origin == null || destination == null) return true;
        return !origin.trim().equalsIgnoreCase(destination.trim());
    }

    @AssertTrue(message = "Flight must have at least 1 seat capacity across cabin classes")
    public boolean isAtLeastOneSeatConfigured() {
        return seatCapacityEconomyClass + seatCapacityBusinessClass + seatCapacityExecutiveClass > 0;
    }
}
