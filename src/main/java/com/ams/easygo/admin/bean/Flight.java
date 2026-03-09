package com.ams.easygo.admin.bean;


public class Flight {
	private int flightId;
	private String FlightName;
	private int carrierId;
	private String carrierName;
	private String origin;
	private String Destination;
	private double AirFare;
	private int seatCapacityEconomyClass;
	private int seatCapacityBusinessClass;
	private int seatCapacityExecutiveClass;

	public Flight(int flightId, String flightName, int carrierId, String carrierName, String origin, String destination,
			double airFare, int seatCapacityEconomyClass, int seatCapacityBusinessClass, int seatCapacityExecutiveClass) {
		super();
		this.flightId = flightId;
		this.FlightName = flightName;
		this.carrierId = carrierId;
		this.carrierName = carrierName;
		this.origin = origin;
		this.Destination = destination;
		this.AirFare = airFare;
		this.seatCapacityEconomyClass = seatCapacityEconomyClass;
		this.seatCapacityBusinessClass = seatCapacityBusinessClass;
		this.seatCapacityExecutiveClass = seatCapacityExecutiveClass;
	}
	
	public Flight() {
		
	}

	public void setFlightId(int flightId) {
		this.flightId = flightId;
	}

	public void setCarrierName(String carrierName) {
		this.carrierName = carrierName;
	}

	public int getFlightId() {
		return this.flightId;
	}

	public String getCarrierName() {
		return this.carrierName;
	}

	public String getFlightName() {
		return this.FlightName;
	}

	public void setFlightName(String flightName) {
		this.FlightName = flightName;
	}

	public int getCarrierId() {
		return this.carrierId;
	}

	public void setCarrierId(int carrierId) {
		this.carrierId = carrierId;
	}

	public String getOrigin() {
		return origin;
	}

	public void setOrigin(String origin) {
		this.origin = origin;
	}

	public String getDestination() {
		return Destination;
	}

	public void setDestination(String destination) {
		Destination = destination;
	}

	public double getAirFare() {
		return this.AirFare;
	}

	public void setAirFare(double airFare) {
		AirFare = airFare;
	}

	public int getSeatCapacityEconomyClass() {
		return seatCapacityEconomyClass;
	}

	public void setSeatCapacityEconomyClass(int seatCapacityEconomyClass) {
		this.seatCapacityEconomyClass = seatCapacityEconomyClass;
	}

	public int getSeatCapacityBusinessClass() {
		return seatCapacityBusinessClass;
	}

	public void setSeatCapacityBusinessClass(int seatCapacityBusinessClass) {
		this.seatCapacityBusinessClass = seatCapacityBusinessClass;
	}

	public int getSeatCapacityExecutiveClass() {
		return seatCapacityExecutiveClass;
	}

	public void setSeatCapacityExecutiveClass(int seatCapacityExecutiveClass) {
		this.seatCapacityExecutiveClass = seatCapacityExecutiveClass;
	}

	@Override
	public String toString() {
		return "Flight [flightId=" + flightId + ", FlightName=" + FlightName + ", carrierId=" + carrierId
				+ ", carrierName=" + carrierName + ", origin=" + origin + ", Destination=" + Destination + ", AirFare="
				+ AirFare + ", seatCapacityEconomyClass=" + seatCapacityEconomyClass + ", seatCapacityBusinessClass="
				+ seatCapacityBusinessClass + ", seatCapacityExecutiveClass=" + seatCapacityExecutiveClass + "]";
	}

}
