package com.ams.easygo.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ams.easygo.admin.bean.Flight;
import com.ams.easygo.admin.service.FlightService;
import com.google.gson.Gson;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class FlightController {

	@Autowired
	private FlightService flightService;

	public FlightController(FlightService flightService) {
		this.flightService = flightService;
	}

	@PostMapping(value = "/flightinsert") // in progress airfare problem
	public String insertFlight(@RequestBody Flight f) {
		System.out.println("Insertion of Flight");
		System.out.println(f.getFlightName());
		boolean t = flightService.insertFlight(f);
		String result = "Insertion Successful";
		if (!t) {
			result = "Failed";
		}
		Gson gson = new Gson();
		String response = gson.toJson(result);
		System.out.println(response);
		return response;
	}

	@DeleteMapping(value = "/flightdelete/{flightId}") // working
	public String deleteFlight(@PathVariable int flightId) {
		System.out.println("Deleting flight details");
		String result = flightService.deleteFlight(flightId);
		Gson gson = new Gson();
		String response = gson.toJson(result);
		System.out.println(response);
		return response;
	}

	@GetMapping(value = "/Flightsearch/{flightId}") // working
	public String getFlightDeatails(@PathVariable int flightId) {
		System.out.println("Seraching for flight");
		Flight f = flightService.getFlightDetails(flightId);
		Gson gson = new Gson();
		String response = gson.toJson(f);
		if (f == null) {
			response = "Flight id not found";
		}
		System.out.println(response);
		return response;
	}

	@GetMapping(value = "/view") // working
	public String getFlightList() {
		System.out.println("List of flights");
		List<Flight> list = flightService.getFlightList();
		Gson gson = new Gson();
		String response = gson.toJson(list);
		if (list.size() == 0) {
			response = "No flights are present";
		}
		System.out.println(response);
		return response;
	}

	@PutMapping(value = "/edit/{flightId}") // working
	public String editFlights(@PathVariable int flightId, @RequestBody Flight f) {
		System.out.println("Editing");
		boolean test = flightService.editFlight(f, flightId);
		String result = "Updated successfully";
		if (!test) {
			result = "Failed to update";
		}
		Gson gson = new Gson();
		String response = gson.toJson(result);
		System.out.println(response);
		return response;
	}
}
