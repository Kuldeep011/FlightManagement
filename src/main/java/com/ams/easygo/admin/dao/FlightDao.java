package com.ams.easygo.admin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.ams.easygo.admin.bean.Flight;
import com.ams.easygo.util.DBUtil;


@Repository
public class FlightDao {

	// Getting all the flight details
	public List<Flight> getFlightList() {
		List<Flight> flightList = new ArrayList<Flight>();
		try {
			Connection con = DBUtil.createConnection();
			PreparedStatement pst = con.prepareStatement("SELECT * FROM FLIGHT");
			ResultSet rs = pst.executeQuery();
			while (rs.next()) {
				Flight obj = new Flight();
				obj.setFlightId(rs.getInt("FlightId"));
				obj.setFlightName(rs.getString("FlightName"));
				int carId=rs.getInt("CarrierID");
				obj.setCarrierId(carId);
				PreparedStatement ps = con.prepareStatement("SELECT CARRIERNAME FROM CARRIER WHERE CARRIERID=?");
				ps.setInt(1, carId);
				ResultSet rs1=ps.executeQuery();
				while(rs1.next()) {
					obj.setCarrierName(rs1.getString("CarrierName"));
				}
				ps.close();
				rs1.close();
				obj.setOrigin(rs.getString("Origin"));
				obj.setDestination(rs.getString("Destination"));
				obj.setAirFare(rs.getDouble("AirFare"));
				obj.setSeatCapacityEconomyClass(rs.getInt("SeatCapacityEconomyClass"));
				obj.setSeatCapacityBusinessClass(rs.getInt("SeatCapacityBusinessClass"));
				obj.setSeatCapacityExecutiveClass(rs.getInt("SeatCapacityExecutiveClass"));
				flightList.add(obj);
			}
			DBUtil.closeAllConnection(con, pst, rs);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return flightList;
	}

	// Getting flight details using flightId
	public Flight getFlightDetails(int flightId) {
		Flight obj = new Flight();
		boolean flag = false;
		try {
			Connection con = DBUtil.createConnection();
			String sql = "SELECT * FROM FLIGHT WHERE FlightID=?";
			PreparedStatement pst = con.prepareStatement(sql);
			pst.setInt(1, flightId);
			ResultSet rs = pst.executeQuery();
			while (rs.next()) {
				obj.setFlightId(rs.getInt("FlightId"));
				obj.setFlightName(rs.getString("FlightName"));
				int carId=rs.getInt("CarrierID");
				obj.setCarrierId(carId);
				PreparedStatement ps = con.prepareStatement("SELECT CARRIERNAME FROM CARRIER WHERE CARRIERID=?");
				ps.setInt(1, carId);
				ResultSet rs1=ps.executeQuery();
				while(rs1.next()) {
					obj.setCarrierName(rs1.getString("CarrierName"));
				}
				ps.close();
				rs1.close();
				obj.setOrigin(rs.getString("Origin"));
				obj.setDestination(rs.getString("Destination"));
				obj.setAirFare(rs.getDouble("AirFare"));
				obj.setSeatCapacityEconomyClass(rs.getInt("SeatCapacityEconomyClass"));
				obj.setSeatCapacityBusinessClass(rs.getInt("SeatCapacityBusinessClass"));
				obj.setSeatCapacityExecutiveClass(rs.getInt("SeatCapacityExecutiveClass"));
				flag = true;
			}
			DBUtil.closeAllConnection(con, pst, rs);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		if (flag)
			return obj;
		else
			return null;
	}

	public boolean insertFlight(Flight f) {
		boolean result = false;
		Connection con = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		PreparedStatement pst = null;
		try {
			con = DBUtil.createConnection();
			String sql1 = "SELECT CARRIERNAME FROM CARRIER WHERE CARRIERID=?";
			ps = con.prepareStatement(sql1);
			ps.setInt(1, f.getCarrierId());
			rs = ps.executeQuery();
			System.out.println(f.toString());

			String sql = "INSERT INTO FLIGHT (FLIGHTNAME,CARRIERID,ORIGIN,DESTINATION,CARRIERNAME,AIRFARE,SEATCAPACITYECONOMYCLASS,SEATCAPACITYBUSINESSCLASS,SEATCAPACITYEXECUTIVECLASS) VALUES (?,?,?,?,?,?,?,?,?)";
			pst = con.prepareStatement(sql);
			pst.setString(1, f.getFlightName());
			pst.setInt(2, f.getCarrierId());
			pst.setString(3, f.getOrigin());
			pst.setString(4, f.getDestination());
			if(rs.next()) {
				pst.setString(5, rs.getString("CARRIERNAME"));
			}
			pst.setDouble(6, f.getAirFare());
			pst.setInt(7, f.getSeatCapacityEconomyClass());
			pst.setInt(8, f.getSeatCapacityBusinessClass());
			pst.setInt(9, f.getSeatCapacityExecutiveClass());
			int t = pst.executeUpdate();
			if (t > 0) {
				result = true;
			}
		} catch (SQLException e) {
			System.out.println("ERROR " + e);
		} finally {
			try {
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
				if (pst != null) {
					pst.close();
				}
				if (con != null) {
					DBUtil.closeAllConnection(con, null, null);// pst and rs are already closed
				}
			} catch (SQLException e) {
				System.out.println("Error closing resources: " + e);
			}
		}
		return result;
	}

	// delete from Flight table
	public String deleteFlight(int flightId) {
		String result ="Flight Id not present";
		try {
			Connection con = DBUtil.createConnection();
			String temp = "Booked";
			PreparedStatement pst1 = con
					.prepareStatement("SELECT * FROM FLIGHTBOOKING WHERE FLIGHTID=? AND BOOKINGSTATUS=?");
			pst1.setInt(1, flightId);
			pst1.setString(2, temp);
			ResultSet rs = pst1.executeQuery();
			int count = 0;
			if (rs.next()) {
				count++;
			}
			if (count > 0) {
				result="Active Bookings are present can't delete the flight";
				System.out.println("Active Bookings are present can't delete the flight");
				DBUtil.closeAllConnection(con, pst1, rs);
				return result;
			}
			PreparedStatement pst = con.prepareStatement("DELETE FROM FLIGHT WHERE FLIGHTID=?");
			pst.setInt(1, flightId);
			int t = pst.executeUpdate();
			if (t > 0) {
				result = "Deleted Successfully";
			}
			DBUtil.closeAllConnection(con, pst, rs);
		} catch (SQLException e) {
			System.out.println("error" + e);
		}
		return result;
	}

	public boolean editFlight(Flight f, int flightId) {
	    boolean result = false;
	    Connection con = null;
	    PreparedStatement pst1 = null;
	    ResultSet rs = null;
	    PreparedStatement pst = null;
	    try {
	        con = DBUtil.createConnection();
	        String query = "SELECT CARRIERNAME FROM CARRIER WHERE CARRIERID=?";
	        pst1 = con.prepareStatement(query);
	        pst1.setInt(1, f.getCarrierId());
	        rs = pst1.executeQuery();
	        String carrierName = null;
	        if(rs.next()){
	             carrierName=rs.getString("CARRIERNAME");
	        }
	        
	        String sql = "UPDATE FLIGHT SET FLIGHTNAME=?,CARRIERID=?,ORIGIN=?,DESTINATION=?,CARRIERNAME=?,AIRFARE=?,SEATCAPACITYECONOMYCLASS=?,SEATCAPACITYBUSINESSCLASS=?,SEATCAPACITYEXECUTIVECLASS=? WHERE FLIGHTID=?";
	        pst = con.prepareStatement(sql);
	        
	        
	        pst.setString(1, f.getFlightName());
	        pst.setInt(2, f.getCarrierId());
	        pst.setString(3, f.getOrigin());
	        pst.setString(4, f.getDestination());
	        pst.setString(5, carrierName);
	        pst.setDouble(6, f.getAirFare());
	        pst.setInt(7, f.getSeatCapacityEconomyClass());
	        pst.setInt(8, f.getSeatCapacityBusinessClass());
	        pst.setInt(9, f.getSeatCapacityExecutiveClass());
	        pst.setInt(10, flightId);
	        int t = pst.executeUpdate();
	        if (t > 0) {
	            result = true;
	        }
	    } catch (Exception e) {
	        System.out.println(e.getMessage());
	    } finally {
	        try {
	             if (pst1 != null) {
	                pst1.close();
	            }
	            if (rs != null) {
	                rs.close();
	            }
	             if (pst != null) {
	                pst.close();
	            }
	            if (con != null) {
	                DBUtil.closeAllConnection(con, null, null); //pst and rs already closed
	            }
	        } catch (Exception ex) {
	            System.out.println(ex.getMessage());
	        }
	    }
	    return result;
	}

}
