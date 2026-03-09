package com.ams.easygo.admin.service;

import java.sql.Date;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ams.easygo.admin.bean.FlightSchedule;
import com.ams.easygo.admin.bean.FlightScheduleResponse;
import com.ams.easygo.admin.bean.FlightSchedule.FlightAlreadyScheduledException;
import com.ams.easygo.admin.bean.FlightSchedule.FlightNotFoundException;
import com.ams.easygo.admin.dao.FlightScheduleDAO;

@Service
public class FlightScheduleService {

	@Autowired
	private FlightScheduleDAO fsd;

	public void FlightSchedule(int id, Date dateOfTravel, String ArrivalTime, String DepartureTime)
			throws ClassNotFoundException {
		if (!fsd.flightExists(id)) {
			throw new FlightNotFoundException("Flight not found with ID: " + id);
		}
		if (fsd.isFlightAlreadyScheduled(id, dateOfTravel)) {
			throw new FlightAlreadyScheduledException("Flight is already scheduled for the selected date");
		}
		fsd.insertFlightSchedule(id, dateOfTravel, ArrivalTime, DepartureTime);
	}

	public FlightScheduleResponse FlightScheduleDelete(int id) throws ClassNotFoundException {
		return fsd.deleteFlightSchedule(id);

	}

	public ArrayList<FlightSchedule> FlightScheduleView() {
		ArrayList<FlightSchedule> fs = fsd.ViewFlightSchedule();
		return fs;
	}
}