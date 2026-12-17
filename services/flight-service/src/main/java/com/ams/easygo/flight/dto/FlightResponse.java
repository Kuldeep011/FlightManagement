package com.ams.easygo.flight.dto;

import com.ams.easygo.flight.entity.Flight;

public record FlightResponse(
    Long flightId, String flightName, Long carrierId, String carrierName,
    String origin, String destination, double airFare,
    int seatCapacityEconomyClass, int seatCapacityBusinessClass, int seatCapacityExecutiveClass
) {
    public static FlightResponse from(Flight f) {
        return new FlightResponse(
            f.getFlightId(), f.getFlightName(), f.getCarrier().getCarrierId(),
            f.getCarrier().getCarrierName(), f.getOrigin(), f.getDestination(),
            f.getAirFare(), f.getSeatCapacityEconomyClass(),
            f.getSeatCapacityBusinessClass(), f.getSeatCapacityExecutiveClass()
        );
    }
}
