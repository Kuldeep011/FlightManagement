package com.ams.easygo.flight.dto;

import jakarta.validation.constraints.*;

public record FlightRequest(
    @NotBlank(message = "Flight name is required") String flightName,
    @NotNull(message = "Carrier ID is required") @Positive Long carrierId,
    @NotBlank(message = "Origin is required") String origin,
    @NotBlank(message = "Destination is required") String destination,
    @Positive(message = "Airfare must be positive") double airFare,
    @Min(0) int seatCapacityEconomyClass,
    @Min(0) int seatCapacityBusinessClass,
    @Min(0) int seatCapacityExecutiveClass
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
