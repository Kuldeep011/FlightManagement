package com.ams.easygo.booking.dto;

import java.time.LocalDate;

public record SeatReservationDto(Long flightId, LocalDate dateOfTravel, String seatCategory, int seats) {}
