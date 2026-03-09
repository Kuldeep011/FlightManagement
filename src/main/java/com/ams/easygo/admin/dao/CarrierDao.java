package com.ams.easygo.admin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.ams.easygo.admin.bean.Carrier;
import com.ams.easygo.util.DBUtil;

@Repository
public class CarrierDao {

    public List<Carrier> getCarrierList() {
        List<Carrier> carrierList = new ArrayList<>();
        try (Connection cn = DBUtil.createConnection();
                PreparedStatement ps = cn.prepareStatement("SELECT * FROM Carrier");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Carrier c = new Carrier();
                c.setCarrierId(rs.getInt("carrierId"));
                c.setCarrierName(rs.getString("CarrierName"));
                c.setDiscountPercentageThirtyDaysAdvanceBooking(
                        rs.getDouble("DiscountPercentageThirtyDaysAdvanceBooking"));
                c.setDiscountPercentageSixtyDaysAdvanceBooking(
                        rs.getDouble("DiscountPercentageSixtyDaysAdvanceBooking"));
                c.setDiscountPercentageNinetyDaysAdvanceBooking(
                        rs.getDouble("DiscountPercentageNinetyDaysAdvanceBooking"));
                c.setBulkBookingDiscount(rs.getDouble("BulkBookingDiscount"));
                c.setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(
                        rs.getDouble("RefundPercentageForTicketCancellation2DaysBeforeTravelDate"));
                c.setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(
                        rs.getDouble("RefundPercentageForTicketCancellation10DaysBeforeTravelDate"));
                c.setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(
                        rs.getDouble("RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate"));
                c.setSilverUserDiscount(rs.getDouble("SilverUserDiscount"));
                c.setGoldUserDiscount(rs.getDouble("GoldUserDiscount"));
                c.setPlatinumUserDiscount(rs.getDouble("PlatinumUserDiscount"));
                carrierList.add(c);
            }
            DBUtil.closeAllConnection(cn, ps, rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return carrierList;
    }

    public Carrier getCarrierDetails(int carrierId) {
        Carrier c = new Carrier();
        boolean f = false;
        try (Connection cn = DBUtil.createConnection();
                PreparedStatement ps = cn.prepareStatement("SELECT * FROM Carrier WHERE CarrierID=?")) {

            ps.setInt(1, carrierId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                c.setCarrierId(rs.getInt("carrierId"));
                c.setCarrierName(rs.getString("CarrierName"));
                c.setDiscountPercentageThirtyDaysAdvanceBooking(
                        rs.getDouble("DiscountPercentageThirtyDaysAdvanceBooking"));
                c.setDiscountPercentageSixtyDaysAdvanceBooking(
                        rs.getDouble("DiscountPercentageSixtyDaysAdvanceBooking"));
                c.setDiscountPercentageNinetyDaysAdvanceBooking(
                        rs.getDouble("DiscountPercentageNinetyDaysAdvanceBooking"));
                c.setBulkBookingDiscount(rs.getDouble("BulkBookingDiscount"));
                c.setRefundPercentageForTicketCancellation2DaysBeforeTravelDate(
                        rs.getDouble("RefundPercentageForTicketCancellation2DaysBeforeTravelDate"));
                c.setRefundPercentageForTicketCancellation10DaysBeforeTravelDate(
                        rs.getDouble("RefundPercentageForTicketCancellation10DaysBeforeTravelDate"));
                c.setRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate(
                        rs.getDouble("RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate"));
                c.setSilverUserDiscount(rs.getDouble("SilverUserDiscount"));
                c.setGoldUserDiscount(rs.getDouble("GoldUserDiscount"));
                c.setPlatinumUserDiscount(rs.getDouble("PlatinumUserDiscount"));
                f = true;
            }
            DBUtil.closeAllConnection(cn, ps, rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (f) {
            return c;
        } else {
            return null;
        }
    }

    public boolean insertCarrier(Carrier carrier) {
        boolean result = false;

        String checkSQL = "SELECT * FROM Carrier WHERE " +
                "CarrierName = ? AND " +
                "DiscountPercentageThirtyDaysAdvanceBooking = ? AND " +
                "DiscountPercentageSixtyDaysAdvanceBooking = ? AND " +
                "DiscountPercentageNinetyDaysAdvanceBooking = ? AND " +
                "BulkBookingDiscount = ? AND " +
                "RefundPercentageForTicketCancellation2DaysBeforeTravelDate = ? AND " +
                "RefundPercentageForTicketCancellation10DaysBeforeTravelDate = ? AND " +
                "RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate = ? AND " +
                "SilverUserDiscount = ? AND " +
                "GoldUserDiscount = ? AND " +
                "PlatinumUserDiscount = ?";

        String insertSQL = "INSERT INTO Carrier (CarrierName, DiscountPercentageThirtyDaysAdvanceBooking, DiscountPercentageSixtyDaysAdvanceBooking, DiscountPercentageNinetyDaysAdvanceBooking, BulkBookingDiscount, RefundPercentageForTicketCancellation2DaysBeforeTravelDate, RefundPercentageForTicketCancellation10DaysBeforeTravelDate, RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate, SilverUserDiscount, GoldUserDiscount, PlatinumUserDiscount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = DBUtil.createConnection()) {

            // Step 1: Duplicate Check
            try (PreparedStatement checkStmt = cn.prepareStatement(checkSQL)) {
                checkStmt.setString(1, carrier.getCarrierName());
                checkStmt.setDouble(2, carrier.getDiscountPercentageThirtyDaysAdvanceBooking());
                checkStmt.setDouble(3, carrier.getDiscountPercentageSixtyDaysAdvanceBooking());
                checkStmt.setDouble(4, carrier.getDiscountPercentageNinetyDaysAdvanceBooking());
                checkStmt.setDouble(5, carrier.getBulkBookingDiscount());
                checkStmt.setDouble(6, carrier.getRefundPercentageForTicketCancellation2DaysBeforeTravelDate());
                checkStmt.setDouble(7, carrier.getRefundPercentageForTicketCancellation10DaysBeforeTravelDate());
                checkStmt.setDouble(8, carrier.getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate());
                checkStmt.setDouble(9, carrier.getSilverUserDiscount());
                checkStmt.setDouble(10, carrier.getGoldUserDiscount());
                checkStmt.setDouble(11, carrier.getPlatinumUserDiscount());

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Duplicate carrier found, skipping insert.");
                        return false;
                    }
                }
            }

            // Step 2: Insert if not duplicate
            try (PreparedStatement pstmt = cn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, carrier.getCarrierName());
                pstmt.setDouble(2, carrier.getDiscountPercentageThirtyDaysAdvanceBooking());
                pstmt.setDouble(3, carrier.getDiscountPercentageSixtyDaysAdvanceBooking());
                pstmt.setDouble(4, carrier.getDiscountPercentageNinetyDaysAdvanceBooking());
                pstmt.setDouble(5, carrier.getBulkBookingDiscount());
                pstmt.setDouble(6, carrier.getRefundPercentageForTicketCancellation2DaysBeforeTravelDate());
                pstmt.setDouble(7, carrier.getRefundPercentageForTicketCancellation10DaysBeforeTravelDate());
                pstmt.setDouble(8, carrier.getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate());
                pstmt.setDouble(9, carrier.getSilverUserDiscount());
                pstmt.setDouble(10, carrier.getGoldUserDiscount());
                pstmt.setDouble(11, carrier.getPlatinumUserDiscount());

                int rowsInserted = pstmt.executeUpdate();
                if (rowsInserted > 0) {
                    result = true;
                    System.out.println("Carrier inserted successfully.");
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return result;
    }

    public boolean deleteCarrier(int carrierId) throws SQLException {
        boolean result = false;
        String checkFlightsSQL = "SELECT COUNT(*) FROM Flight WHERE CarrierID = ?";
        Connection conn = DBUtil.createConnection();
        try (
                PreparedStatement checkFlightsStmt = conn.prepareStatement(checkFlightsSQL)) {
            checkFlightsStmt.setInt(1, carrierId);
            ResultSet rs = checkFlightsStmt.executeQuery();
            int flightCount = 0;
            if (rs.next()) {
                flightCount = rs.getInt(1);
            }

            if (flightCount > 0) {
                System.out.println(
                        "Cannot delete carrier. " + flightCount + " flight(s) are associated with this carrier.");
                System.out
                        .println("Remove All Flights Mapped to this Carrier before deleting this Carrier for system.");
                conn.rollback();
                return false;
            }

            String deleteCarrierSQL = "DELETE FROM Carrier WHERE CarrierID = ?";
            try (PreparedStatement deleteCarrierStmt = conn.prepareStatement(deleteCarrierSQL)) {
                deleteCarrierStmt.setInt(1, carrierId);
                int rows = deleteCarrierStmt.executeUpdate();
                if (rows > 0) {
                    result = true;
                    System.out.println("Carrier Information successfully removed from system.");
                } else {
                    result = false;
                    System.out.println(
                            "Either the data is incorrect or no Carrier Information is available for the given Carrier ID.");
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            System.out.println("Error during removal: " + e.getMessage());
        }
        return result;
    }

    public boolean updateCarrier(int carrierId, Carrier carrier) {
        boolean result = false;
        String updateSQL = "UPDATE Carrier SET CarrierName=?, DiscountPercentageThirtyDaysAdvanceBooking=?, DiscountPercentageSixtyDaysAdvanceBooking=?, DiscountPercentageNinetyDaysAdvanceBooking=?, BulkBookingDiscount=?, RefundPercentageForTicketCancellation2DaysBeforeTravelDate=?, RefundPercentageForTicketCancellation10DaysBeforeTravelDate=?, RefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate=?, SilverUserDiscount=?, GoldUserDiscount=?, PlatinumUserDiscount=? WHERE CarrierID=?";
        try (Connection cn = DBUtil.createConnection();
                PreparedStatement pstmt = cn.prepareStatement(updateSQL)) {
            pstmt.setString(1, carrier.getCarrierName());
            pstmt.setDouble(2, carrier.getDiscountPercentageThirtyDaysAdvanceBooking());
            pstmt.setDouble(3, carrier.getDiscountPercentageSixtyDaysAdvanceBooking());
            pstmt.setDouble(4, carrier.getDiscountPercentageNinetyDaysAdvanceBooking());
            pstmt.setDouble(5, carrier.getBulkBookingDiscount());
            pstmt.setDouble(6, carrier.getRefundPercentageForTicketCancellation2DaysBeforeTravelDate());
            pstmt.setDouble(7, carrier.getRefundPercentageForTicketCancellation10DaysBeforeTravelDate());
            pstmt.setDouble(8, carrier.getRefundPercentageForTicketCancellation20DaysOrMoreBeforeTravelDate());
            pstmt.setDouble(9, carrier.getSilverUserDiscount());
            pstmt.setDouble(10, carrier.getGoldUserDiscount());
            pstmt.setDouble(11, carrier.getPlatinumUserDiscount());
            pstmt.setDouble(12, carrierId);
            // Setting CarrierID for WHERE condition
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                result = true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return result;
    }

}
