package com.ams.easygo.booking.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.ams.easygo.booking.bean.Flight;
import com.ams.easygo.util.DBUtil;

public class FlightDao {
	public List<Flight> getFlightDetails(String Origin, String Destination, Date date) {
		List<Flight> FlightList = new ArrayList<>();
		String query = "SELECT * "
				+ "FROM Flight f JOIN FlightSchedule fs ON f.FlightID = fs.FlightID "
				+ "WHERE f.Origin = ? AND f.Destination = ? AND fs.DateOfTravel = ?";
		
		String cap="SELECT BusinessClassBookedCount,EconomyClassBookedCount,ExecutiveClassBookedCount from FlightSchedule where FlightID=?";
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn.prepareStatement(query);
			PreparedStatement ps1 = cn.prepareStatement(cap);
			
			ps.setString(1, Origin.toUpperCase());
			ps.setString(2, Destination.toUpperCase());
			ps.setDate(3, date);
			ResultSet rs = ps.executeQuery();
			
			
			while (rs.next()) {
				
				int fid=rs.getInt("FlightID");
				ps1.setInt(1, fid);
				ResultSet rs1=ps1.executeQuery();
				rs1.next();
				Flight fs = new Flight(rs.getInt("FlightID"), rs.getString("FlightName"), rs.getInt("CarrierID"),
						rs.getString("Origin"), rs.getString("Destination"), rs.getString("CarrierName"),
						date, rs.getInt("airfare"), rs.getInt("SeatCapacityEconomyClass")-rs1.getInt("EconomyClassBookedCount"),
						rs.getInt("SeatCapacityBusinessClass")-rs1.getInt("BusinessClassBookedCount"), rs.getInt("SeatCapacityExecutiveClass")-rs1.getInt("ExecutiveClassBookedCount"), rs.getTime("ArrivalTime"),rs.getTime("DepartureTime")) ;
				
				FlightList.add(fs);
				rs1.close();
			}
			
			DBUtil.closeAllConnection(cn, ps, rs);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return FlightList;
	}
}
