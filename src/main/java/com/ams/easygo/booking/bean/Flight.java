package com.ams.easygo.booking.bean;

import java.sql.Date;
import java.sql.Time;

public class Flight {
	private int FlightID;
	private String FlightName;
	private int CarrierID;
	private String Origin;
	private String Destination;
	private String CarrierName;
	private Date DateOfTravel;
	private double airfare;
	private int SeatCapacityEconomyClass;
	private int SeatCapacityBusinessClass;
	private int SeatCapacityExecutiveClass;
	private Time ArrivalTime,DepartureTime;
	

	public Flight(int flightID, String flightName, int carrierID, String origin, String destination, String carrierName,
			Date dateOfTravel, double airfare, int seatCapacityEconomyClass, int seatCapacityBusinessClass,
			int seatCapacityExecutiveClass, Time ArrivalTime, Time DepartureTime) {
		super();
		FlightID = flightID;
		FlightName = flightName;
		CarrierID = carrierID;
		Origin = origin;
		Destination = destination;
		CarrierName = carrierName;
		DateOfTravel = dateOfTravel;
		this.airfare = airfare;
		SeatCapacityEconomyClass = seatCapacityEconomyClass;
		SeatCapacityBusinessClass = seatCapacityBusinessClass;
		SeatCapacityExecutiveClass = seatCapacityExecutiveClass;
		this.ArrivalTime = ArrivalTime;
		this.DepartureTime = DepartureTime;
	}
	
	public Flight() {
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "Flight [FlightID=" + FlightID + ", FlightName=" + FlightName + ", CarrierID=" + CarrierID + ", Origin="
				+ Origin + ", Destination=" + Destination + ", CarrierName=" + CarrierName + ", DateOfTravel="
				+ DateOfTravel + ", airfare=" + airfare + ", SeatCapacityEconomyClass=" + SeatCapacityEconomyClass
				+ ", SeatCapacityBusinessClass=" + SeatCapacityBusinessClass + ", SeatCapacityExecutiveClass="
				+ SeatCapacityExecutiveClass + ", ArrivalTime=" + ArrivalTime + ", DepartureTime=" + DepartureTime
				+ "]";
	}

	public Time getaTime() {
		return ArrivalTime;
	}

	public void setaTime(Time aTime) {
		this.ArrivalTime = aTime;
	}

	public Time getdTime() {
		return DepartureTime;
	}

	public void setdTime(Time dTime) {
		this.DepartureTime = dTime;
	}

	public int getFlightID() {
		return FlightID;
	}

	public void setFlightID(int flightID) {
		FlightID = flightID;
	}

	public String getFlightName() {
		return FlightName;
	}

	public void setFlightName(String flightName) {
		FlightName = flightName;
	}

	public int getCarrierID() {
		return CarrierID;
	}

	public void setCarrierID(int carrierID) {
		CarrierID = carrierID;
	}

	public String getOrigin() {
		return Origin;
	}

	public void setOrigin(String origin) {
		Origin = origin;
	}

	public String getDestination() {
		return Destination;
	}

	public void setDestination(String destination) {
		Destination = destination;
	}

	public String getCarrierName() {
		return CarrierName;
	}

	public void setCarrierName(String carrierName) {
		CarrierName = carrierName;
	}

	public Date getDateOfTravel() {
		return DateOfTravel;
	}

	public void setDateOfTravel(Date dateOfTravel) {
		DateOfTravel = dateOfTravel;
	}

	public double getAirfare() {
		return airfare;
	}

	public void setAirfare(double airfare) {
		this.airfare = airfare;
	}

	public int getSeatCapacityEconomyClass() {
		return SeatCapacityEconomyClass;
	}

	public void setSeatCapacityEconomyClass(int seatCapacityEconomyClass) {
		SeatCapacityEconomyClass = seatCapacityEconomyClass;
	}

	public int getSeatCapacityBusinessClass() {
		return SeatCapacityBusinessClass;
	}

	public void setSeatCapacityBusinessClass(int seatCapacityBusinessClass) {
		SeatCapacityBusinessClass = seatCapacityBusinessClass;
	}

	public int getSeatCapacityExecutiveClass() {
		return SeatCapacityExecutiveClass;
	}

	public void setSeatCapacityExecutiveClass(int seatCapacityExecutiveClass) {
		SeatCapacityExecutiveClass = seatCapacityExecutiveClass;
	}
}
