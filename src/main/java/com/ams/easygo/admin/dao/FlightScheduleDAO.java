package com.ams.easygo.admin.dao;
import java.sql.Statement;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import org.springframework.stereotype.Repository;

import com.ams.easygo.admin.bean.FlightSchedule;
import com.ams.easygo.admin.bean.FlightScheduleResponse;
import com.ams.easygo.admin.bean.FlightSchedule.FlightAlreadyScheduledException;
import com.ams.easygo.admin.bean.FlightSchedule.FlightNotFoundException;
import com.ams.easygo.util.DBUtil;


@Repository
public class FlightScheduleDAO {

		public void insertFlightSchedule(int flightId, Date dateOfTravel,String ArrivalTime,String DepartureTime) {
        Connection con = DBUtil.createConnection();
        PreparedStatement flightCheckStmt = null;
        PreparedStatement scheduleCheckStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet flightRs = null;
        ResultSet scheduleRs = null;

        try {
            // Step 1: Check if the flightId exists in the Flight table
            String flightCheckQuery = "SELECT * FROM Flight WHERE FlightId = ?";
            flightCheckStmt = con.prepareStatement(flightCheckQuery);
            flightCheckStmt.setInt(1, flightId);
            flightRs = flightCheckStmt.executeQuery();

            if (!flightRs.next()) {
                throw new FlightNotFoundException("Flight not found with ID: " + flightId);
            }

            // Step 2: Check if the flight is already scheduled
            String scheduleCheckQuery = "SELECT * FROM FlightSchedule WHERE FlightId = ? AND DateofTravel = ?";
            scheduleCheckStmt = con.prepareStatement(scheduleCheckQuery);
            scheduleCheckStmt.setInt(1, flightId);
            scheduleCheckStmt.setDate(2, new java.sql.Date(dateOfTravel.getTime()));
            scheduleRs = scheduleCheckStmt.executeQuery();

            if (scheduleRs.next()) {
                throw new FlightAlreadyScheduledException("Flight is already scheduled for the selected date: " + dateOfTravel);
            }

            // Step 3: Insert the flight schedule
            String insertQuery = "INSERT INTO FlightSchedule (FlightId, DateofTravel, ArrivalTime,DepartureTime) VALUES (?,?,?,?)";
            insertStmt = con.prepareStatement(insertQuery);
            insertStmt.setInt(1, flightId);
            insertStmt.setDate(2, new java.sql.Date(dateOfTravel.getTime()));
            insertStmt.setTime(3,Time.valueOf(ArrivalTime));
            insertStmt.setTime(4,Time.valueOf(DepartureTime));
            
            
            insertStmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e.getMessage(), e);
        } finally {
            try {
                if (scheduleRs != null) scheduleRs.close();
                if (scheduleCheckStmt != null) scheduleCheckStmt.close();
                if (flightRs != null) flightRs.close();
                if (flightCheckStmt != null) flightCheckStmt.close();
                if (insertStmt != null) insertStmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
            DBUtil.closeAllConnection(con, null, null);
        }
    }

    // Method to check if a flight exists
    public boolean flightExists(int flightId) {
        Connection con = DBUtil.createConnection();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        boolean exists = false;

        try {
            String query = "SELECT COUNT(*) FROM Flight WHERE FlightId = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, flightId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                exists = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
            DBUtil.closeAllConnection(con, null, null);
        }
        return exists;
    }

    // Method to check if a flight is already scheduled
    public boolean isFlightAlreadyScheduled(int flightId, Date dateOfTravel) {
        Connection con = DBUtil.createConnection();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        boolean isScheduled = false;

        try {
            String query = "SELECT COUNT(*) FROM FlightSchedule WHERE FlightId = ? AND DateofTravel = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, flightId);
            stmt.setDate(2, new java.sql.Date(dateOfTravel.getTime()));
            rs = stmt.executeQuery();

            if (rs.next()) {
                isScheduled = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
            DBUtil.closeAllConnection(con, null, null);
        }

        return isScheduled;
    }

	    
    public FlightScheduleResponse deleteFlightSchedule(int id) {
        double totalRefund = 0;
        double compensation = 0;

        // Use try-with-resources for automatic resource management
        try (Connection con = DBUtil.createConnection();
             PreparedStatement pst1 = con.prepareStatement("SELECT * FROM FlightSchedule WHERE FlightScheduleID=?")) {
            
            pst1.setInt(1, id);
            try (ResultSet rs = pst1.executeQuery()) {
                if (rs.next()) {
                    int fid = rs.getInt("flightId");
                    Date dot = rs.getDate("DateOfTravel");

                    // Prepare the second query
                    String selectSQL = "SELECT BookingID, UserID, BookingAmount FROM FlightBooking WHERE FlightID = ? AND DateOfTravel = ? AND BookingStatus = 'Booked'";
                    try (PreparedStatement pstmt = con.prepareStatement(selectSQL)) {
                        pstmt.setInt(1, fid);
                        pstmt.setDate(2, dot);
                        try (ResultSet rs1 = pstmt.executeQuery()) {
                            LocalDate currentDate = LocalDate.now();
                            LocalDate travelLocalDate = dot.toLocalDate();
                            long daysToTravel = java.time.temporal.ChronoUnit.DAYS.between(currentDate, travelLocalDate);

                            while (rs1.next()) {
                                double amount = rs1.getDouble("BookingAmount");
                                totalRefund += amount;

                                // Calculate compensation
                                if (daysToTravel <= 7) {
                                    compensation += amount * 0.10;
                                }
                            }
                        }
                    }

                    double totalLoss = totalRefund + compensation;

                    // Delete the flight schedule
                    try (PreparedStatement pst = con.prepareStatement("DELETE FROM FlightSchedule WHERE FlightScheduleID=?")) {
                        pst.setInt(1, id);
                        int n = pst.executeUpdate();
                        if (n > 0) {
                            System.out.println("FlightSchedule deleted successfully.");
                        }
                    }
                    
                   
            	    
                    // Return the response object
                    return new FlightScheduleResponse(totalRefund, compensation, totalLoss);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); 
           
        }

        // Return a response with zeros if no schedule was found or an error occurred
        return new FlightScheduleResponse(0, 0, 0);
    }

	public ArrayList<FlightSchedule> ViewFlightSchedule() {
		
		 Connection con = DBUtil.createConnection();
		 ArrayList<FlightSchedule> fs=new ArrayList<>();
		 
		 try {
			 String str="select * from FlightSchedule";
			 Statement smt=con.createStatement();
		     ResultSet rs=smt.executeQuery(str);
		     
		     while(rs.next()) {
		    	 FlightSchedule fs1=new FlightSchedule();
		    	 fs1.setFlightScheduleId(rs.getInt("FlightScheduleId"));
		    	 fs1.setFlightId(rs.getInt("FlightId"));
		    	 fs1.setDateOfTravel(rs.getDate("Dateoftravel"));
		    	 
		    	Time arrivalTime = rs.getTime("ArrivalTime");		    	
		    	if (arrivalTime != null) {
		    	    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss"); 
		    	    String arrivalTimeString = sdf.format(arrivalTime);
		    	    fs1.setArrivalTime(arrivalTimeString); 
		    	} else {
		    	    fs1.setArrivalTime(null); 
		    	}
		    	
		    	Time departureTime = rs.getTime("DepartureTime");		    	
		    	if (arrivalTime != null) {
		    	    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss"); 
		    	    String departureTimeString = sdf.format(departureTime);
		    	    fs1.setDepartureTime(departureTimeString); 
		    	} else {
		    	    fs1.setDepartureTime(null); 
		    	}
		    	
		    	 
		    	 fs1.setBusinessClassBookedCount(rs.getInt("BusinessClassBookedCount"));
		    	 fs1.setEconomyClassBookedCount(rs.getInt("EconomyClassBookedCount"));
		    	 fs1.setExecutiveClassBookedCount(rs.getInt("ExecutiveClassBookedCount"));
		    	 
		    	 fs.add(fs1);
		     }
		     
		     rs.close();
		     smt.close();
		     con.close();
			 
		 }catch(Exception e) {
			 System.out.println(e.getMessage());
		 }
		
		return fs;
	}
}