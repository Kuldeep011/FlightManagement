package com.ams.easygo.admin.bean;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.sql.Date;

public class FlightSchedule {
	
	public static class FlightNotFoundException extends RuntimeException {
	    public FlightNotFoundException(String message) {
	        super(message);
	    }
	}

	public static class FlightAlreadyScheduledException extends RuntimeException {
	    public FlightAlreadyScheduledException(String message) {
	        super(message);
	    }
	}

    @JsonProperty("flightScheduleId")
    private int flightScheduleId;

    @JsonProperty("flightId")
    private int flightId;

    @JsonProperty("dateOfTravel")
    private Date dateOfTravel;
    
    @JsonProperty("ArrivalTime")
    private String ArrivalTime;
    
    @JsonProperty("DepartureTime")
    private String DepartureTime;
    

    @JsonProperty("businessClassBookedCount")
    private int businessClassBookedCount;

    @JsonProperty("economyClassBookedCount")
    private int economyClassBookedCount;

    @JsonProperty("executiveClassBookedCount")
    private int executiveClassBookedCount;

    public FlightSchedule() {}

    public FlightSchedule(int flightScheduleId, int flightId, Date dateOfTravel,String ArrivalTime,String DepartureTime,
                          int businessClassBookedCount, int economyClassBookedCount, int executiveClassBookedCount) {
        this.flightScheduleId = flightScheduleId;
        this.flightId = flightId;
        this.dateOfTravel = dateOfTravel;
        this.ArrivalTime=ArrivalTime;
        this.DepartureTime=DepartureTime;
        this.businessClassBookedCount = businessClassBookedCount;
        this.economyClassBookedCount = economyClassBookedCount;
        this.executiveClassBookedCount = executiveClassBookedCount;
    }

    // Getters
    public int getFlightScheduleId() { return flightScheduleId; }
    public int getFlightId() { return flightId; }
    public Date getDateOfTravel() { return dateOfTravel; }
    public String getArrivalTime() {return ArrivalTime;}
    public String getDepartureTime() {return DepartureTime;}
    public int getBusinessClassBookedCount() { return businessClassBookedCount; }
    public int getEconomyClassBookedCount() { return economyClassBookedCount; }
    public int getExecutiveClassBookedCount() { return executiveClassBookedCount; }

    // Setters
    public void setFlightScheduleId(int flightScheduleId) { this.flightScheduleId = flightScheduleId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }
    public void setDateOfTravel(Date dateOfTravel) { this.dateOfTravel = dateOfTravel; }
    public String setArrivalTime(String ArrivalTime) {return this.ArrivalTime=ArrivalTime;}
    public String setDepartureTime(String DepartureTime) { return this.DepartureTime=DepartureTime;}
    public void setBusinessClassBookedCount(int count) { this.businessClassBookedCount = count; }
    public void setEconomyClassBookedCount(int count) { this.economyClassBookedCount = count; }
    public void setExecutiveClassBookedCount(int count) { this.executiveClassBookedCount = count; }

	@Override
	public String toString() {
		return "FlightSchedule [flightScheduleId=" + flightScheduleId + ", flightId=" + flightId + ", dateOfTravel="
				+ dateOfTravel + ", ArrivalTime=" + ArrivalTime + ", DepartureTime=" + DepartureTime
				+ ", businessClassBookedCount=" + businessClassBookedCount + ", economyClassBookedCount="
				+ economyClassBookedCount + ", executiveClassBookedCount=" + executiveClassBookedCount + "]";
	}


}