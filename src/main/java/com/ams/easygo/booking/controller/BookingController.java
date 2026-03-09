package com.ams.easygo.booking.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.ams.easygo.booking.bean.Flight;
import com.ams.easygo.booking.service.FlightSearch;
import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.booking.bean.Booking;
import com.ams.easygo.booking.service.BookingService;
import com.google.gson.Gson;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class BookingController {
	@RequestMapping(value = "/getUID/{uname}", method = RequestMethod.GET)
	public int getUserId(@PathVariable String uname) {
		
		System.out.println("getuseid");
		System.out.println(uname);
		BookingService service = new BookingService();
		int userid = service.getUserId(uname);
		Gson gson = new Gson();
		String response = gson.toJson(userid);
		System.out.println(response);
		return userid;		
	}
	@PostMapping("/update/{userId}")
	public String updateUser(@PathVariable int userId, @RequestBody Customer cus) {
		BookingService service = new BookingService();
		boolean updated = service.updateUser(userId, cus.getPassword(), cus.getUserCategory(), cus.getPhone(), cus.getEmailId(), cus.getAddress1(), cus.getAddress2(), cus.getCity(), cus.getState(), cus.getCountry(), cus.getZipCode(), cus.getDob());
		if (updated) {
			return  ("User updated successfully.");
		} else {
			return ("User update failed.");
		}
	}
	
	@RequestMapping(value = "/search", method = RequestMethod.POST)
	public String getFlightList(@RequestBody Flight flight) {
		System.out.println(flight.getOrigin() + flight.getDestination() + flight.getDateOfTravel());
		FlightSearch service = new FlightSearch();
		List<Flight> flightList = service.getFlightList(flight.getOrigin(), flight.getDestination(),
				flight.getDateOfTravel());
		Gson gson = new Gson();
		String response = gson.toJson(flightList);
		System.out.println(response);
		return response;
	}

	@RequestMapping(value = "/bookingHistory/upcoming/{userid}", method = RequestMethod.GET)
	public String getUpcommingBooking(@PathVariable long userid) {
		System.out.println("getBookingHistory");
		BookingService service = new BookingService();
		List<Booking> upcommingHistory = service.getUpcomingBooking(userid);
		Gson gson = new Gson();
		String response = gson.toJson(upcommingHistory);
		System.out.println(response);
		return response;
	}

	@RequestMapping(value = "/bookingHistory/completed/{userid}", method = RequestMethod.GET)
	public String getCompletedBooking(@PathVariable long userid) {
		System.out.println("getBookingHistory");
		BookingService service = new BookingService();
		List<Booking> completedHistory = service.getCompletedBooking(userid);
		Gson gson = new Gson();
		String response = gson.toJson(completedHistory);
		System.out.println(response);
		return response.equals("[]") ? "No Completed Bookings Found!" : response;
	}

	@RequestMapping(value = "/bookingHistory/cancelled/{userid}", method = RequestMethod.GET)
	public String getCancelledBooking(@PathVariable long userid) {
		System.out.println("getBookingHistory");
		BookingService service = new BookingService();
		List<Booking> cancelledHistory = service.getCancelledBooking(userid);
		Gson gson = new Gson();
		String response = gson.toJson(cancelledHistory);
		System.out.println(response);
		return response.equals("[]") ? "No Cancelled Bookings Found!" : response;
	}

	@RequestMapping(value = "/bookingsaved", method = RequestMethod.POST)
	public String insertBooking(@RequestBody Booking c) {
		System.out.println("Inserting booking details");
		BookingService service = new BookingService();
		boolean t = service.insertBooking(c);
		String result = "Booking successfully";
		if (!t) {
			result = "Booking failed";
		}
		Gson gson = new Gson();
		String response = gson.toJson(result);
		System.out.println(response);
		return response;
	}

	@RequestMapping(value = "/cancelBooking/{bookingId}", method = RequestMethod.POST)
	public static double cancelTicket(@PathVariable int bookingId) {
		System.out.println("Cancelling booking details");
		BookingService service = new BookingService();
		double t = service.cancelBooking(bookingId);
		System.out.println(t);
		return t;
	}

	@RequestMapping(value = "/customerdelete/{customerId}", method = RequestMethod.DELETE)
	public String deleteCustomer(@PathVariable int customerId) {
		System.out.println("Deleting customer details");
		BookingService service = new BookingService();
		boolean t = service.deleteCustomer(customerId);
		String result = "Customer deleted successfully...";
		if (t == false) {
			result = "Customer deletion failed!!!";
		}
		Gson gson = new Gson();
		String response = gson.toJson(result);
		System.out.println(response);
		return response;
	}
}
