package com.ams.easygo.booking.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.ams.easygo.booking.bean.Booking;
import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.util.DBUtil;
import com.ams.easygo.util.PasswordUtil;

public class BookingDao {
	public int getUserId(String uname) {
		int userid=0;
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn
					.prepareStatement("SELECT USERID FROM USERS WHERE USERNAME=?");
			

			ps.setString(1, uname);
			
			ResultSet rs = ps.executeQuery();
			rs.next();
			userid=rs.getInt("userid");	
			
			DBUtil.closeAllConnection(cn, ps, rs);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return userid;
	}
	@Autowired
	static PasswordUtil pass ;
	public static boolean updateCustomer(int userId, Customer customer) {
		Connection conn = DBUtil.createConnection();
		PreparedStatement pstmt = null;
		boolean success = false;

		try {
			pstmt = conn.prepareStatement(
					"UPDATE USERS SET  Password=?, Role=?, CustomerCategory=?, Phone=?, EmailId=?, Address1=?, Address2=?, City=?, State=?, Country=?, ZipCode=?, DOB=?, IsLogined=? WHERE UserID=?");

//			pstmt.setString(1, customer.getUserName());
			pstmt.setString(1, pass.hashPassword(customer.getPassword()));
			pstmt.setString(2, "Customer");
			pstmt.setString(3, customer.getUserCategory());
			pstmt.setLong(4, customer.getPhone());
			pstmt.setString(5, customer.getEmailId());
			pstmt.setString(6, customer.getAddress1());
			pstmt.setString(7, customer.getAddress2());
			pstmt.setString(8, customer.getCity());
			pstmt.setString(9, customer.getState());
			pstmt.setString(10, customer.getCountry());
			pstmt.setLong(11, customer.getZipCode());
			pstmt.setDate(12, new java.sql.Date(customer.getDob().getTime()));
			pstmt.setBoolean(13, customer.getisLogined());
			pstmt.setLong(14, userId);

			success = pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeAllConnection(conn, pstmt, null);
		}
		return success;
	}


	public List<Booking> getUpcomingBooking(long userid) {
		List<Booking> bookingList = new ArrayList<Booking>();
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn
					.prepareStatement("SELECT * FROM FLIGHTBOOKING WHERE USERID=? AND DATEOFTRAVEL > ? AND BOOKINGSTATUS=?");
			LocalDate currDate = LocalDate.now();

			ps.setLong(1, userid);
			ps.setString(2, currDate.toString());
			ps.setString(3, "Booked");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Booking c = new Booking(rs.getInt("BOOKINGID"), rs.getInt("FLIGHTID"), rs.getInt("NOOFSEATS"),
						rs.getLong("USERID"), rs.getString("SEATCATEGORY"), rs.getString("BOOKINGSTATUS"),
						rs.getDate("DATEOFTRAVEL"), rs.getDouble("BOOKINGAMOUNT"));
				bookingList.add(c);
			}
			DBUtil.closeAllConnection(cn, ps, rs);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return bookingList;
	}

	public List<Booking> getCompletedBooking(long userid) {
		List<Booking> bookingList = new ArrayList<Booking>();
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn
					.prepareStatement("SELECT * FROM FLIGHTBOOKING WHERE USERID=? AND DATEOFTRAVEL < ?  AND BOOKINGSTATUS=?");
			LocalDate currDate = LocalDate.now(); // Create a date object

			ps.setLong(1, userid);
			ps.setString(2, currDate.toString());
			ps.setString(3, "Booked");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Booking c = new Booking(rs.getInt("BOOKINGID"), rs.getInt("FLIGHTID"), rs.getInt("NOOFSEATS"),
						rs.getLong("USERID"), rs.getString("SEATCATEGORY"), rs.getString("BOOKINGSTATUS"),
						rs.getDate("DATEOFTRAVEL"), rs.getDouble("BOOKINGAMOUNT"));
				bookingList.add(c);
			}
			DBUtil.closeAllConnection(cn, ps, rs);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return bookingList;
	}

	// Fetching Cancelled Booking Details
	public List<Booking> getCancelledBooking(long userid) {
		List<Booking> bookingList = new ArrayList<Booking>();
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn
					.prepareStatement("SELECT * FROM FLIGHTBOOKING WHERE USERID=? AND BookingStatus= ?");

			ps.setLong(1, userid);
			ps.setString(2, "Cancelled");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Booking c = new Booking(rs.getInt("BOOKINGID"), rs.getInt("FLIGHTID"), rs.getInt("NOOFSEATS"),
						rs.getLong("USERID"), rs.getString("SEATCATEGORY"), rs.getString("BOOKINGSTATUS"),
						rs.getDate("DATEOFTRAVEL"), rs.getDouble("BOOKINGAMOUNT"));
				bookingList.add(c);
			}
			DBUtil.closeAllConnection(cn, ps, rs);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return bookingList;
	}

	public double discountCalculation(Booking b) throws SQLException {

		Connection cn = DBUtil.createConnection();
		Statement st = cn.createStatement();
		PreparedStatement ps = cn.prepareStatement("SELECT CUSTOMERCATEGORY FROM USERS WHERE USERID=?");
		ps.setLong(1, b.getUserId());
		ResultSet rs = ps.executeQuery();
		rs.next();
		String category = rs.getString("CUSTOMERCATEGORY");
		ps.close();
		rs.close();

		ps = cn.prepareStatement("SELECT CARRIERID FROM FLIGHT WHERE FLIGHTID=?");
		ps.setInt(1, b.getFlightId());
		rs = ps.executeQuery();
		rs.next();
		int carid = rs.getInt("carrierid");
		ps.close();
		rs.close();

		ps = cn.prepareStatement("SELECT * FROM CARRIER WHERE CARRIERID=?");
		ps.setInt(1, carid);
		rs = ps.executeQuery();
		rs.next();

		double disSilver = rs.getDouble("SilverUserDiscount");
		System.out.println(disSilver);
		double disGold = rs.getDouble("GoldUserDiscount");
		double disPlatinum = rs.getDouble("PlatinumUserDiscount");

		double dis30DAB = rs.getDouble("DiscountPercentageThirtyDaysAdvanceBooking");
		double dis60DAB = rs.getDouble("DiscountPercentageSixtyDaysAdvanceBooking");
		double dis90DAB = rs.getDouble("DiscountPercentageNinetyDaysAdvanceBooking");
		double bulkDis = rs.getDouble("BULKBOOKINGDISCOUNT");

		LocalDate currentDate = LocalDate.now();
		long days = java.time.temporal.ChronoUnit.DAYS.between(currentDate, b.getDate().toLocalDate());

		rs = st.executeQuery("SELECT Airfare FROM FLIGHT WHERE FLIGHTID = " + b.getFlightId());
		rs.next();
		double airfare = rs.getDouble("Airfare");
		

		double singleTicketPrice = 0, daysDis = 0, membershipDis = 0;

		if (category.equalsIgnoreCase("Silver")) {
			membershipDis = airfare - airfare * (disSilver / 100.0);
			System.out.println(membershipDis);
			if (days >= 90) {
				daysDis = membershipDis - membershipDis * (dis90DAB / 100.0);
			} else if (days >= 60) {
				daysDis = membershipDis - membershipDis * (dis60DAB / 100.0);
			} else if (days >= 30) {
				daysDis = membershipDis - membershipDis * (dis30DAB / 100.0);
			}
			else {
				daysDis=membershipDis;
			}
			
			

		} else if (category.equalsIgnoreCase("Gold")) {
			membershipDis = airfare - airfare * (disGold / 100.0);
			if (days >= 90) {
				daysDis = membershipDis - membershipDis * (dis90DAB / 100.0);
			} 
			else if (days >= 60) {
				daysDis = membershipDis - membershipDis * (dis60DAB / 100.0);
			} 
			else if (days >= 30) {
				daysDis = membershipDis - membershipDis * (dis30DAB / 100.0);
			}
			else {
				daysDis=membershipDis;
			}
		
		} else if (category.equalsIgnoreCase("Platinum")) {
			membershipDis = airfare - airfare * (disPlatinum / 100.0);
			if (days >= 90) {
				daysDis = membershipDis - membershipDis * (dis90DAB / 100.0);
			} else if (days >= 60) {
				daysDis = membershipDis - membershipDis * (dis60DAB / 100.0);
			} else if (days >= 30) {
				daysDis = membershipDis - membershipDis * (dis30DAB / 100.0);
			}
			else {
				daysDis=membershipDis;
			}
		} else {
			membershipDis = airfare;
			if (days >= 90) {
				daysDis = membershipDis - membershipDis * (dis90DAB / 100.0);
			} else if (days >= 60) {
				daysDis = membershipDis - membershipDis * (dis60DAB / 100.0);
			} else if (days >= 30) {
				daysDis = membershipDis - membershipDis * (dis30DAB / 100.0);
			}
			else {
				daysDis=membershipDis;
			}
		}

		if (b.getNoOfSeats() >= 10) {
			daysDis = daysDis - daysDis * (bulkDis / 100.0);
		}

		
		singleTicketPrice = daysDis;
		System.out.println("airfare="+singleTicketPrice);
		return singleTicketPrice;

	}

	// Saving Customer Booking Details
	public boolean insertBooking(Booking b) throws SQLException {
		boolean result = false;
		Connection cn = DBUtil.createConnection();
		Statement st = cn.createStatement();
		ResultSet rs = null;
		int n = 0;
		Time aTime=null,dTime=null;
		PreparedStatement ps = null, ps1 = null;
		System.out.println(b.toString());
		if (b.getSeatCategory().equalsIgnoreCase("Economy")) {
			String sql = "SELECT ECONOMYCLASSBOOKEDCOUNT, ARRIVALTIME, DEPARTURETIME FROM FLIGHTSCHEDULE WHERE FLIGHTID = ? AND DATEOFTRAVEL= ?";
			ps1 = cn.prepareStatement(sql);
			ps1.setInt(1, b.getFlightId());
			ps1.setDate(2, b.getDate());
			rs = ps1.executeQuery();

			rs.next();
			n = rs.getInt("ECONOMYCLASSBOOKEDCOUNT");
			aTime=rs.getTime("ARRIVALTIME");
			dTime=rs.getTime("DEPARTURETIME");
			ps1 = null;
			rs = null;

			rs = st.executeQuery(
					"SELECT SeatCapacityEconomyClass, Airfare FROM FLIGHT WHERE FLIGHTID = " + b.getFlightId());
			rs.next();
			int n1 = rs.getInt("SeatCapacityEconomyClass");
//			int airfare = rs.getInt("Airfare");
			int res = n1 - n;
			if (res > b.getNoOfSeats()) {
				ps = cn.prepareStatement(
						"INSERT INTO FLIGHTBOOKING(FLIGHTID,USERID,NOOFSEATS,SEATCATEGORY,DATEOFTRAVEL,ARRIVALTIME, DEPARTURETIME,BOOKINGSTATUS,BOOKINGAMOUNT) VALUES(?,?,?,?,?,?,?,?,?)");
				ps.setInt(1, b.getFlightId());
				ps.setLong(2, b.getUserId());
				ps.setInt(3, b.getNoOfSeats());
				ps.setString(4, b.getSeatCategory());
				ps.setDate(5, b.getDate());
				ps.setTime(6, aTime);
				ps.setTime(7, dTime);
				ps.setString(8, "Booked");
				ps.setDouble(9, b.getNoOfSeats() * discountCalculation(b));
				System.out.println("======="+b.getNoOfSeats());
				st.executeUpdate("UPDATE FLIGHTSCHEDULE SET ECONOMYCLASSBOOKEDCOUNT =" + (n + b.getNoOfSeats())
						+ " WHERE FLIGHTID = " + b.getFlightId());
			} else {
				System.out.println("Something went wrong!");
			}
		}

		else if (b.getSeatCategory().equalsIgnoreCase("Executive")) {
			String sql = "SELECT EXECUTIVECLASSBOOKEDCOUNT FROM FLIGHTSCHEDULE WHERE FLIGHTID = ? AND DATEOFTRAVEL= ?";
			ps1 = cn.prepareStatement(sql);
			ps1.setInt(1, b.getFlightId());
			ps1.setDate(2, b.getDate());
			rs = ps1.executeQuery();

			rs.next();
			n = rs.getInt("EXECUTIVECLASSBOOKEDCOUNT");
			ps1 = null;
			rs = null;

			rs = st.executeQuery(
					"SELECT SeatCapacityExecutiveClass, Airfare FROM FLIGHT WHERE FLIGHTID = " + b.getFlightId());
			rs.next();
			int n1 = rs.getInt("SeatCapacityExecutiveClass");
//			int airfare = rs.getInt("Airfare");

			int res = n1 - n;
			System.out.println(res + " " + n1 + " " + n);
			System.out.println(b.getNoOfSeats());
			if (res > b.getNoOfSeats()) {
				ps = cn.prepareStatement(
						"INSERT INTO FLIGHTBOOKING(FLIGHTID,USERID,NOOFSEATS,SEATCATEGORY,DATEOFTRAVEL,ARRIVALTIME, DEPARTURETIME,BOOKINGSTATUS,BOOKINGAMOUNT) VALUES(?,?,?,?,?,?,?,?,?)");
				ps.setInt(1, b.getFlightId());
				ps.setLong(2, b.getUserId());
				ps.setInt(3, b.getNoOfSeats());
				ps.setString(4, b.getSeatCategory());
				ps.setDate(5, b.getDate());
				ps.setTime(6, aTime);
				ps.setTime(7, dTime);
				ps.setString(8, "Booked");
			
				ps.setDouble(9, b.getNoOfSeats() * discountCalculation(b) * 5);

				st.executeUpdate("UPDATE FLIGHTSCHEDULE SET EXECUTIVECLASSBOOKEDCOUNT =" + (n + b.getNoOfSeats())
						+ " WHERE FLIGHTID = " + b.getFlightId());
			} else {
				System.out.println("Something went wrong!");
			}
		}

		else if (b.getSeatCategory().equalsIgnoreCase("Business")) {
			String sql = "SELECT BUSINESSCLASSBOOKEDCOUNT FROM FLIGHTSCHEDULE WHERE FLIGHTID = ? AND DATEOFTRAVEL= ?";
			ps1 = cn.prepareStatement(sql);
			ps1.setInt(1, b.getFlightId());
			ps1.setDate(2, b.getDate());
			rs = ps1.executeQuery();

			rs.next();
			n = rs.getInt("BUSINESSCLASSBOOKEDCOUNT");
			ps1 = null;
			rs = null;

			rs = st.executeQuery(
					"SELECT SeatCapacityBusinessClass,Airfare FROM FLIGHT WHERE FLIGHTID = " + b.getFlightId());
			rs.next();
			int n1 = rs.getInt("SeatCapacityBusinessClass");
//			int airfare = rs.getInt("Airfare");
			int res = n1 - n;

			if (res > b.getNoOfSeats()) {
				ps = cn.prepareStatement(
						"INSERT INTO FLIGHTBOOKING(FLIGHTID,USERID,NOOFSEATS,SEATCATEGORY,DATEOFTRAVEL,ARRIVALTIME, DEPARTURETIME,BOOKINGSTATUS,BOOKINGAMOUNT) VALUES(?,?,?,?,?,?,?,?,?)");
				ps.setInt(1, b.getFlightId());
				ps.setLong(2, b.getUserId());
				ps.setInt(3, b.getNoOfSeats());
				ps.setString(4, b.getSeatCategory());
				ps.setDate(5, b.getDate());
				ps.setTime(6, aTime);
				ps.setTime(7, dTime);
				ps.setString(8, "Booked");
				ps.setDouble(9, b.getNoOfSeats() * discountCalculation(b) * 2);

				st.executeUpdate("UPDATE FLIGHTSCHEDULE SET BUSINESSCLASSBOOKEDCOUNT =" + (b.getNoOfSeats() + n)
						+ " WHERE FLIGHTID = " + b.getFlightId());
			} else {
				System.out.println("Something went wrong!");
			}
		}

		if (ps == null)
			return false;

		int t = ps.executeUpdate();

		if (t > 0) {
			result = true;
		}
		DBUtil.closeAllConnection(cn, ps, null);

		return result;
	}

	public boolean deleteCustomer(int custId) {
		boolean result = false;
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn.prepareStatement("DELETE FROM CUSTOMER WHERE CUST_ID=?");
			ps.setInt(1, custId);
			int t = ps.executeUpdate();
			if (t > 0) {
				result = true;
			}
			DBUtil.closeAllConnection(cn, ps, null);
		} catch (SQLException ex) {
			System.out.println(ex.getMessage());
		}
		return result;
	}

	// Cancel booking flight

	public double cancelBooking(int bid) {

		boolean result = false;
		double refundAmount=0;
		try {
			Connection cn = DBUtil.createConnection();
			PreparedStatement ps = cn.prepareStatement("SELECT * FROM FLIGHTBOOKING WHERE BOOKINGID=?");
			ps.setInt(1, bid);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {

				LocalDate currentDate = LocalDate.now();
				LocalDate travelDate = rs.getDate("dateoftravel").toLocalDate();

				Date date = rs.getDate("dateoftravel");
				String seatcat = rs.getString("SEATCATEGORY");
				int noOfseat = rs.getInt("NOOFSEATS");
				int flightid = rs.getInt("FLIGHTID");
				double bookingamount = rs.getDouble("BookingAmount");
				ps.close();

				System.out.println(seatcat);

				result = true;

				ps = cn.prepareStatement("SELECT * FROM FLIGHT WHERE FLIGHTID=?");
				ps.setInt(1, flightid);
				ResultSet rs1 = ps.executeQuery();
				rs1.next();
				int carid = rs1.getInt("CARRIERID");
				ps.close();

				ps = cn.prepareStatement("SELECT * FROM CARRIER WHERE CARRIERID=?");
				ps.setInt(1, carid);
				ResultSet rs2 = ps.executeQuery();
				rs2.next();
				int refund2daybefore = rs2.getInt("RefundPercentageForTicketCancellation2DaysBeforeTravelDate");
				int refund10daybefore = rs2.getInt("RefundPercentageForTicketCancellation10DaysBeforeTravelDate");
				int refund20daybefore = rs2.getInt("RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate");
				rs2.close();
				rs1.close();

				long days = java.time.temporal.ChronoUnit.DAYS.between(currentDate, travelDate);

				double refundPercentage = 0.0;

				if (days > 2 && days <= 10) {
					refundPercentage = refund2daybefore / 100.0;
				} else if (days > 10 && days <= 20) {
					refundPercentage = refund10daybefore / 100.0;
				} else if (days > 20) {
					refundPercentage = refund20daybefore / 100.0;
				}

				if (refundPercentage > 0) {
					double deductedAmount = bookingamount * refundPercentage;
					refundAmount = (bookingamount - deductedAmount);
					System.out.println("Refund amount: " + refundAmount);
				} else {
					System.out.println("Refund amount: 0.0");
				}

				String sql = "";
				int count = 0;

				if (seatcat.equalsIgnoreCase("Economy")) {
					sql = "UPDATE FLIGHTSCHEDULE SET ECONOMYCLASSBOOKEDCOUNT=? WHERE FLIGHTID=? AND DATEOFTRAVEL=?";

					PreparedStatement ps1 = cn.prepareStatement(
							"SELECT ECONOMYCLASSBOOKEDCOUNT FROM FLIGHTSCHEDULE WHERE FLIGHTID=? AND DATEOFTRAVEL=?");
					ps1.setInt(1, flightid);
					ps1.setDate(2, date);
					ResultSet rr = ps1.executeQuery();
					rr.next();
					count = rr.getInt("ECONOMYCLASSBOOKEDCOUNT");
					ps1.close();

					ps1 = cn.prepareStatement(sql);
					ps1.setInt(1, count - noOfseat);
					ps1.setInt(2, flightid);
					ps1.setDate(3, date);
					ps1.executeUpdate();
					ps1.close();

				} else if (seatcat.equalsIgnoreCase("Executive")) {
					sql = "UPDATE FLIGHTSCHEDULE SET EXECUTIVECLASSBOOKEDCOUNT=? WHERE FLIGHTID=? AND DATEOFTRAVEL=?";

					PreparedStatement ps1 = cn.prepareStatement(
							"SELECT EXECUTIVECLASSBOOKEDCOUNT FROM FLIGHTSCHEDULE WHERE FLIGHTID=? AND DATEOFTRAVEL=?");
					ps1.setInt(1, flightid);
					ps1.setDate(2, date);
					ResultSet rr = ps1.executeQuery();
					rr.next();
					count = rr.getInt("EXECUTIVECLASSBOOKEDCOUNT");
					ps1.close();

					ps1 = cn.prepareStatement(sql);
					ps1.setInt(1, count - noOfseat);
					ps1.setInt(2, flightid);
					ps1.setDate(3, date);
					ps1.executeUpdate();
					ps1.close();

				} else if (seatcat.equalsIgnoreCase("Business")) {
					sql = "UPDATE FLIGHTSCHEDULE SET BUSINESSCLASSBOOKEDCOUNT=? WHERE FLIGHTID=? AND DATEOFTRAVEL=?";

					PreparedStatement ps1 = cn.prepareStatement(
							"SELECT BUSINESSCLASSBOOKEDCOUNT FROM FLIGHTSCHEDULE WHERE FLIGHTID=? AND DATEOFTRAVEL=?");
					ps1.setInt(1, flightid);
					ps1.setDate(2, date);
					ResultSet rr = ps1.executeQuery();
					rr.next();
					count = rr.getInt("BUSINESSCLASSBOOKEDCOUNT");
					ps1.close();

					ps1 = cn.prepareStatement(sql);
					ps1.setInt(1, count - noOfseat);
					ps1.setInt(2, flightid);
					ps1.setDate(3, date);
					ps1.executeUpdate();
					ps1.close();

				}

				ps = cn.prepareStatement("UPDATE FLIGHTBOOKING SET BOOKINGSTATUS=? WHERE BOOKINGID=?");
				ps.setString(1, "Cancelled");
				ps.setInt(2, bid);
				ps.executeUpdate();
				DBUtil.closeAllConnection(cn, ps, null);
			}
		} catch (SQLException ex) {
			System.out.println(ex);
			result = false;
		}
		return refundAmount;
	}
}
