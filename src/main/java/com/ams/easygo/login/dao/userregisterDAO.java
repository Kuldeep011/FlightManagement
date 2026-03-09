package com.ams.easygo.login.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.login.bean.acknow;
import com.ams.easygo.util.DBUtil;


public class userregisterDAO {
	public static void createCustomer(Customer customer) {
		Connection conn = DBUtil.createConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement("INSERT INTO USERS(UserName,Password,Role,CustomerCategory,Phone,EmailId,Address1,Address2,City,State,Country,ZipCode,DOB,IsLogined)  VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?)");
            pstmt.setString(1, customer.getUserName());
            pstmt.setString(2, customer.getPassword());
            pstmt.setLong(5, customer.getPhone());
            pstmt.setString(6, customer.getEmailId());
            pstmt.setString(7, customer.getAddress1());
            pstmt.setString(8, customer.getAddress2());
            pstmt.setString(9, customer.getCity());
            pstmt.setString(10, customer.getState());
            pstmt.setString(11, customer.getCountry());
            pstmt.setLong(12, customer.getZipCode());
            pstmt.setDate(13, new java.sql.Date(customer.getDob().getTime()));
            pstmt.setString(3, customer.getRole());
            pstmt.setString(4, customer.getUserCategory());
            pstmt.setBoolean(14, customer.getisLogined());
            pstmt.executeUpdate();
            System.out.println("Customer " + customer.getUserName() + " is inserted successfully");
        } catch (SQLException e) {
            System.out.println("Issue in saving Customer Information. Please check the data and try again");
            e.printStackTrace();
        } finally {
        	DBUtil.closeAllConnection(conn, pstmt, rs);
        }
    }
	
	public static acknow getUserIdByCustomer(String email) {
		Connection conn = DBUtil.createConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
       
        try {
        	 pstmt = conn.prepareStatement("Select UserID,UserName from users where EmailId=?");
        	 pstmt.setString(1, email);
        	 rs = pstmt.executeQuery();
	            if (rs.next()) {
	            	return new acknow(rs.getInt("UserId"), rs.getString("UserName"));
	            }
	            
	            
        }catch (SQLException e) {
            e.printStackTrace();
        } finally {
        	DBUtil.closeAllConnection(conn, pstmt, rs);
        }
        return null;
	}

	}
