package com.ams.easygo.dto.booking;

import com.ams.easygo.entity.Booking;
import com.ams.easygo.entity.enums.BookingStatus;
import com.ams.easygo.entity.enums.SeatCategory;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingResponse(
    Long bookingId,
    Long flightId,
    String flightName,
    String carrierName,
    String origin,
    String destination,
    Long userId,
    int noOfSeats,
    SeatCategory seatCategory,
    LocalDate dateOfTravel,
    LocalTime arrivalTime,
    LocalTime departureTime,
    BookingStatus bookingStatus,
    double bookingAmount,
    Double refundAmount,
    String passengerNames
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
            b.getBookingId(),
            b.getFlight().getFlightId(),
            b.getFlight().getFlightName(),
            b.getFlight().getCarrier().getCarrierName(),
            b.getFlight().getOrigin(),
            b.getFlight().getDestination(),
            b.getUser().getUserId(),
            b.getNoOfSeats(),
            b.getSeatCategory(),
            b.getDateOfTravel(),
            b.getArrivalTime(),
            b.getDepartureTime(),
            b.getBookingStatus(),
            b.getBookingAmount(),
            b.getRefundAmount(),
            b.getPassengerNames()
        );
    }
}
