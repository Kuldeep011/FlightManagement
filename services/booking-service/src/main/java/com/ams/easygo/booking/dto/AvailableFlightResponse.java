package com.ams.easygo.booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableFlightResponse(
    Long flightScheduleId, Long flightId, String flightName, Long carrierId, String carrierName,
    String origin, String destination, LocalDate dateOfTravel, LocalTime arrivalTime,
    LocalTime departureTime, double airFare,
    int availableEconomySeats, int availableBusinessSeats, int availableExecutiveSeats
) {}
