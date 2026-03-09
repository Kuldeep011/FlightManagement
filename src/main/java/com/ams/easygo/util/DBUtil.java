package com.ams.easygo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBUtil {
	public static Connection createConnection() {
		String databaseURL = "jdbc:derby:amsDb;create=true";
//		String databaseURL = "jdbc:derby:C:\\Users\\Lenovo\\Desktop\\tcs doc\\EMS\\springboot\\EMS\\EMS\\ElectricityManagementDB;create=true";
		Connection cn = null;
		try {
			cn = DriverManager.getConnection(databaseURL);
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
		return cn;
	}

	public static void closeAllConnection(Connection cn, PreparedStatement ps, ResultSet rs) {
		try {
			if (rs != null) {
				rs.close();
			}
			if (ps != null) {
				ps.close();
			}
			if (cn != null) {
				cn.close();
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	public static void main(String[] args) {
		Connection con = createConnection();
		try {
			Tables.createTables(con);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
