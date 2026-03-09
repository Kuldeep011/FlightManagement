package com.ams.easygo.admin.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ams.easygo.admin.bean.Flight;
import com.ams.easygo.admin.dao.FlightDao;

@Service
public class FlightService {
	@Autowired
	private FlightDao flightdao;

	public FlightService(FlightDao flightdao) {
		this.flightdao = flightdao;
	}

	public List<Flight> getFlightList() {
		return flightdao.getFlightList();
	}

	public Flight getFlightDetails(int flightId) {
		return flightdao.getFlightDetails(flightId);
	}

	public boolean insertFlight(Flight f) {
		return flightdao.insertFlight(f);
	}

	public String deleteFlight(int flightId) {
		return flightdao.deleteFlight(flightId);
	}

	public boolean editFlight(Flight f, int flightId) {
		return flightdao.editFlight(f, flightId);
	}
}
