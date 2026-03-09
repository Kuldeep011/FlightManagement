package com.ams.easygo.admin.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ams.easygo.admin.bean.*;
import com.ams.easygo.admin.bean.FlightSchedule.FlightAlreadyScheduledException;
import com.ams.easygo.admin.bean.FlightSchedule.FlightNotFoundException;
import com.ams.easygo.admin.service.FlightScheduleService;
import com.google.gson.Gson;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:4200")


@RequestMapping("/api/v1/flightservice")

public class FlightScheduleController {
	// http://localhost:8080/api/v1/flightservice

	@Autowired
	private FlightScheduleService Fss;


	
	@PostMapping
	public ResponseEntity<String> FlightScheduleInsert(@RequestBody FlightSchedule flightSchedule) {
	    try {
	        System.out.println(flightSchedule.toString());
	        Fss.FlightSchedule(flightSchedule.getFlightId(), flightSchedule.getDateOfTravel(),flightSchedule.getArrivalTime(),flightSchedule.getDepartureTime());
	        return ResponseEntity.ok("Flight scheduled successfully");
	    } catch (FlightNotFoundException e) { 
	        System.out.println("FlightNotFoundException: " + e.getMessage());
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	    } catch (FlightAlreadyScheduledException e) { 
	        System.out.println("FlightAlreadyScheduledException: " + e.getMessage());
	        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
	    } catch (Exception e) {
	        System.out.println("Exception: " + e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Server error: " + e.getMessage());
	    }
	}

		
	@DeleteMapping("deletes/{flightScheduleId}")
	public ResponseEntity<FlightScheduleResponse> deleteFlightSchedule(@PathVariable int flightScheduleId) throws ClassNotFoundException {
	    
		FlightScheduleResponse arr = Fss.FlightScheduleDelete(flightScheduleId);
		
	    
	    // Assuming arr contains totalRefund, compensation, and totalLoss in that order
	    double totalRefund = arr.getTotalRefund();
	    double compensation = arr.getCompensation();
	    double totalLoss = arr.getTotalLoss();
	    
	   
	    FlightScheduleResponse response = new FlightScheduleResponse(totalRefund, compensation, totalLoss);
	    
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	@GetMapping
	public String FlightScheduleView() {
		ArrayList<FlightSchedule> fs = Fss.FlightScheduleView();
		Gson gson = new Gson();
		return gson.toJson(fs);
	}

}