package com.ams.easygo.booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleContextDto(
    Long flightScheduleId, Long flightId, String flightName, String origin, String destination,
    double airFare, LocalDate dateOfTravel, LocalTime arrivalTime, LocalTime departureTime,
    CarrierDto carrier
) {
    public record CarrierDto(
        Long carrierId, String carrierName,
        double discountPercentageThirtyDaysAdvanceBooking,
        double discountPercentageSixtyDaysAdvanceBooking,
        double discountPercentageNinetyDaysAdvanceBooking,
        double bulkBookingDiscount,
        double refundPercentageForTicketCancellation2DaysBeforeTravelDate,
        double refundPercentageForTicketCancellation10DaysBeforeTravelDate,
        double refundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate,
        double silverUserDiscount, double goldUserDiscount, double platinumUserDiscount
    ) {}
}
