package com.ams.easygo.booking.service;

import java.sql.Date;
import java.util.List;
import com.ams.easygo.booking.bean.Flight;
import com.ams.easygo.booking.dao.FlightDao;

public class FlightSearch {
	private FlightDao flightDao = new FlightDao();

	public List<Flight> getFlightList(String Origin, String Destination, Date date) {
		return flightDao.getFlightDetails(Origin, Destination, date);
	}
}