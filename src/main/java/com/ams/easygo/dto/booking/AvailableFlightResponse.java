package com.ams.easygo.dto.booking;

import com.ams.easygo.entity.Flight;
import com.ams.easygo.entity.FlightSchedule;
import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableFlightResponse(
    Long flightScheduleId,
    Long flightId,
    String flightName,
    Long carrierId,
    String carrierName,
    String origin,
    String destination,
    LocalDate dateOfTravel,
    LocalTime arrivalTime,
    LocalTime departureTime,
    double airFare,
    int availableEconomySeats,
    int availableBusinessSeats,
    int availableExecutiveSeats
) {
    public static AvailableFlightResponse from(FlightSchedule fs) {
        Flight f = fs.getFlight();
        return new AvailableFlightResponse(
            fs.getFlightScheduleId(),
            f.getFlightId(),
            f.getFlightName(),
            f.getCarrier().getCarrierId(),
            f.getCarrier().getCarrierName(),
            f.getOrigin(),
            f.getDestination(),
            fs.getDateOfTravel(),
            fs.getArrivalTime(),
            fs.getDepartureTime(),
            f.getAirFare(),
            Math.max(0, f.getSeatCapacityEconomyClass() - fs.getEconomyClassBookedCount()),
            Math.max(0, f.getSeatCapacityBusinessClass() - fs.getBusinessClassBookedCount()),
            Math.max(0, f.getSeatCapacityExecutiveClass() - fs.getExecutiveClassBookedCount())
        );
    }
}
