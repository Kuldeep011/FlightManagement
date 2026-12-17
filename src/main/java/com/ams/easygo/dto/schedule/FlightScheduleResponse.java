package com.ams.easygo.dto.schedule;

import com.ams.easygo.entity.FlightSchedule;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlightScheduleResponse(
    Long flightScheduleId,
    Long flightId,
    String flightName,
    String carrierName,
    String origin,
    String destination,
    LocalDate dateOfTravel,
    LocalTime arrivalTime,
    LocalTime departureTime,
    int economyClassBookedCount,
    int businessClassBookedCount,
    int executiveClassBookedCount
) {
    public static FlightScheduleResponse from(FlightSchedule fs) {
        return new FlightScheduleResponse(
            fs.getFlightScheduleId(),
            fs.getFlight().getFlightId(),
            fs.getFlight().getFlightName(),
            fs.getFlight().getCarrier().getCarrierName(),
            fs.getFlight().getOrigin(),
            fs.getFlight().getDestination(),
            fs.getDateOfTravel(),
            fs.getArrivalTime(),
            fs.getDepartureTime(),
            fs.getEconomyClassBookedCount(),
            fs.getBusinessClassBookedCount(),
            fs.getExecutiveClassBookedCount()
        );
    }
}
