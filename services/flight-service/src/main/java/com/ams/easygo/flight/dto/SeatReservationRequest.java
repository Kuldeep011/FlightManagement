package com.ams.easygo.flight.dto;

import java.time.LocalDate;

public record SeatReservationRequest(
    Long flightId,
    LocalDate dateOfTravel,
    String seatCategory,
    int seats
) {}
