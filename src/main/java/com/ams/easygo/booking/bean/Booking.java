package com.ams.easygo.booking.bean;

import java.sql.Date;

public class Booking {
	private int bookingId, flightId, noOfSeats;
	private long userId;
	private String seatCategory, bookingStatus;
	private Date date;
	private double bookingAmmount;

	public Booking(int bookingId, int flightId, int noOfSeats, long userId, String seatCategory, String bookingStatus,
			Date date, double bookingAmmount) {
		super();
		this.bookingId = bookingId;
		this.flightId = flightId;
		this.noOfSeats = noOfSeats;
		this.userId = userId;
		this.seatCategory = seatCategory;
		this.bookingStatus = bookingStatus;
		this.date = date;
		this.bookingAmmount = bookingAmmount;
	}

	public int getBookingId() {
		return bookingId;
	}

	public void setBookingId(int bookingId) {
		this.bookingId = bookingId;
	}

	public int getFlightId() {
		return flightId;
	}

	public void setFlightId(int flightId) {
		this.flightId = flightId;
	}

	public int getNoOfSeats() {
		return noOfSeats;
	}

	public void setNoOfSeats(int noOfSeats) {
		this.noOfSeats = noOfSeats;
	}

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public String getSeatCategory() {
		return seatCategory;
	}

	public void setSeatCategory(String seatCategory) {
		this.seatCategory = seatCategory;
	}

	public String getBookingStatus() {
		return bookingStatus;
	}

	public void setBookingStatus(String bookingStatus) {
		this.bookingStatus = bookingStatus;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public Booking() {
		super();
	}

	public double getBookingAmmount() {
		return bookingAmmount;
	}

	public void setBookingAmmount(double bookingAmmount) {
		this.bookingAmmount = bookingAmmount;
	}

	@Override
	public String toString() {
		return "Booking [bookingId=" + bookingId + ", flightId=" + flightId + ", noOfSeats=" + noOfSeats + ", userId="
				+ userId + ", seatCategory=" + seatCategory + ", bookingStatus=" + bookingStatus + ", date=" + date
				+ ", bookingAmmount=" + bookingAmmount + "]";
	}

}
