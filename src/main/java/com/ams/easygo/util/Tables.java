
package com.ams.easygo.util;

import java.sql.*;

public class Tables {
	public static void createTables(Connection conn) throws SQLException {
		Statement stmt = conn.createStatement();
		try {
			createUserTable(stmt);
			createCarrierTable(stmt);
			createFlightTable(stmt);
			createFlightBookingTable(stmt);
			createFlightScheduleTable(stmt);
			stmt.close();
			conn.close();
			System.out.println("Tables checked/created successfully.");
		} catch (SQLException e) {
			System.out.println("Error during table creation: " + e.getMessage());
		}
	}

	private static void createUserTable(Statement stmt) throws SQLException {
        String sql = "CREATE TABLE Users ("
                + "UserID INT GENERATED ALWAYS AS IDENTITY (START WITH 20001, INCREMENT BY 1),"
                + "PRIMARY KEY (UserID)," + "UserName VARCHAR(255) NOT NULL, " + "Password VARCHAR(255) NOT NULL, "
                + "Role VARCHAR(20) NOT NULL, " + "CustomerCategory VARCHAR(20), " + "Phone BIGINT NOT NULL, "
                + "EmailId VARCHAR(255) NOT NULL UNIQUE, " + "Address1 VARCHAR(255), " + "Address2 VARCHAR(255), "
                + "City VARCHAR(100), " + "State VARCHAR(100), " + "Country VARCHAR(100), " +"IsLoging BOOLEAN ,"+ "ZipCode BIGINT, "
                + "DOB DATE, " +"IsLogined BOOLEAN, "+ "CHECK (Role IN ('Admin', 'Customer')), "
                + "CHECK (CustomerCategory IN ('Silver', 'Gold', 'Platinum'))" + ")";
        executeTableCreation(stmt, sql, "Users");
    }

	private static void createCarrierTable(Statement stmt) throws SQLException {
		String sql = "CREATE TABLE Carrier ("
				+ "CarrierID INT GENERATED ALWAYS AS IDENTITY (START WITH 101, INCREMENT BY 1),"
				+ "PRIMARY KEY (CarrierID)," + "CarrierName VARCHAR(50),"
				+ "DiscountPercentageThirtyDaysAdvanceBooking DOUBLE,"
				+ "DiscountPercentageSixtyDaysAdvanceBooking DOUBLE,"
				+ "DiscountPercentageNinetyDaysAdvanceBooking DOUBLE," + "BulkBookingDiscount DOUBLE,"
				+ "RefundPercentageForTicketCancellation2DaysBeforeTravelDate DOUBLE,"
				+ "RefundPercentageForTicketCancellation10DaysBeforeTravelDate DOUBLE,"
				+ "RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate DOUBLE,"
				+ "SilverUserDiscount DOUBLE,"
				+ "GoldUserDiscount DOUBLE," + "PlatinumUserDiscount DOUBLE" + ")";
		executeTableCreation(stmt, sql, "Carrier");
	}

	private static void createFlightTable(Statement stmt) throws SQLException {
		String sql = "CREATE TABLE Flight("
				+ "FlightID INT GENERATED ALWAYS AS IDENTITY (START WITH 11, INCREMENT BY 1), "
				+ "FlightName VARCHAR(100) NOT NULL, " + "CarrierID INT, " + "Origin VARCHAR(100) NOT NULL, "
				+ "Destination VARCHAR(100) NOT NULL, " + "CarrierName VARCHAR(100), " + "DateOfTravel DATE, "
				+ "AirFare DOUBLE NOT NULL, " + "SeatCapacityEconomyClass INT, " + "SeatCapacityBusinessClass INT, "
				+ "SeatCapacityExecutiveClass INT, " + "PRIMARY KEY (FlightID), "
				+ "FOREIGN KEY (CarrierID) REFERENCES Carrier(CarrierID) ON DELETE CASCADE" + ")";
		executeTableCreation(stmt, sql, "Flight");
	}

	private static void createFlightBookingTable(Statement stmt) throws SQLException {
		String sql = "CREATE TABLE FlightBooking ("
				+ "BookingID INT GENERATED ALWAYS AS IDENTITY (START WITH 3001, INCREMENT BY 1),"
				+ "PRIMARY KEY (BookingID)," + "FlightID INT, " + "UserID INT, " + "NoOfSeats INT, "
				+ "SeatCategory VARCHAR(20) CHECK (SeatCategory IN ('Economy', 'Executive', 'Business')), "
				+ "DateOfTravel DATE, " + "ArrivalTime TIME," + "DepartureTime TIME,"
				+ "BookingStatus VARCHAR(20) CHECK (BookingStatus IN ('Booked', 'Travel Completed', 'Cancelled')), "
				+ "BookingAmount DOUBLE, " + "FOREIGN KEY (FlightID) REFERENCES Flight(FlightID) ON DELETE CASCADE, "
				+ "FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE )";
		executeTableCreation(stmt, sql, "FlightBooking");
	}

	private static void createFlightScheduleTable(Statement stmt) throws SQLException {
		String sql = "CREATE TABLE FlightSchedule ("
				+ "FlightScheduleID INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY," + "FlightID INT,"
				+ "DateOfTravel DATE," + "ArrivalTime TIME," + "DepartureTime TIME,"
				+ "BusinessClassBookedCount INT DEFAULT 0,"
				+ "EconomyClassBookedCount INT DEFAULT 0," + "ExecutiveClassBookedCount INT DEFAULT 0,"
				+ "FOREIGN KEY (FlightID) REFERENCES Flight(FlightID)" + ")";
		executeTableCreation(stmt, sql, "FlightSchedule");
	}

	private static void executeTableCreation(Statement stmt, String sql, String tableName) {
		try {
			stmt.executeUpdate(sql);
		} catch (SQLException e) {
			if (e.getSQLState().equals("X0Y32")) {
			} else {
				System.out.println("Error creating " + tableName + " table: " + e.getMessage());
			}
		}
	}
}