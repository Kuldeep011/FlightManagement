package com.ams.easygo.booking.dto;

import com.ams.easygo.booking.entity.Booking;
import com.ams.easygo.booking.entity.enums.BookingStatus;
import com.ams.easygo.booking.entity.enums.SeatCategory;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingResponse(
    Long bookingId, Long flightId, String flightName, String carrierName,
    String origin, String destination, Long userId, int noOfSeats,
    SeatCategory seatCategory, LocalDate dateOfTravel, LocalTime arrivalTime,
    LocalTime departureTime, BookingStatus bookingStatus, double bookingAmount,
    Double refundAmount, String passengerNames
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
            b.getBookingId(), b.getFlightId(), b.getFlightName(), b.getCarrierName(),
            b.getOrigin(), b.getDestination(), b.getUserId(), b.getNoOfSeats(),
            b.getSeatCategory(), b.getDateOfTravel(), b.getArrivalTime(),
            b.getDepartureTime(), b.getBookingStatus(), b.getBookingAmount(),
            b.getRefundAmount(), b.getPassengerNames()
        );
    }
}
