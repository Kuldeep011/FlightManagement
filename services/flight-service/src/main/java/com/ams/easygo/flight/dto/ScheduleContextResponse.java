package com.ams.easygo.flight.dto;

import com.ams.easygo.flight.entity.Carrier;
import com.ams.easygo.flight.entity.Flight;
import com.ams.easygo.flight.entity.FlightSchedule;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleContextResponse(
    Long flightScheduleId,
    Long flightId,
    String flightName,
    String origin,
    String destination,
    double airFare,
    LocalDate dateOfTravel,
    LocalTime arrivalTime,
    LocalTime departureTime,
    CarrierResponse carrier
) {
    public static ScheduleContextResponse from(FlightSchedule fs) {
        Flight f = fs.getFlight();
        Carrier c = f.getCarrier();
        return new ScheduleContextResponse(
            fs.getFlightScheduleId(), f.getFlightId(), f.getFlightName(),
            f.getOrigin(), f.getDestination(), f.getAirFare(),
            fs.getDateOfTravel(), fs.getArrivalTime(), fs.getDepartureTime(),
            CarrierResponse.from(c)
        );
    }
}
