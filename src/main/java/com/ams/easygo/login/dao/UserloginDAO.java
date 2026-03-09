package com.ams.easygo.login.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ams.easygo.login.bean.loginrole;
//import com.ams.easygo.login.service.Users;
import com.ams.easygo.util.DBUtil;
import com.ams.easygo.util.PasswordUtil;
//import com.ems.utility.DBConnection;
import com.ams.easygo.login.bean.Users;
@Repository
public class UserloginDAO {
	
	public static int getUserByCredentials(int userId, String Password) {
		
		Connection cn = DBUtil.createConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            	
        	ps = cn.prepareStatement("SELECT ROLE,password FROM Users WHERE userid = ? ");
	            ps.setInt(1, userId);
	            
	            
            
	            rs = ps.executeQuery();
	            if (rs.next()) {
	            	String storedHashedPasswordString = rs.getString("password");
	            	String roleString = rs.getString("Role");
	            	if(PasswordUtil.checkPassword(Password,storedHashedPasswordString)) {
	            		return roleString.equalsIgnoreCase("Admin") ? 1 : 2;
	            	}
	            }
	            
            }
         catch (SQLException e) {
            e.printStackTrace();
        } finally {
        	DBUtil.closeAllConnection(cn, ps, rs);
        }
        return 0;
	}
	
	public static loginrole getUserByName(int userId) {
		Connection cn = DBUtil.createConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
        		ps = cn.prepareStatement("Select UserID,UserName,Role,IsLogined from users WHERE userid = ?");
	            ps.setInt(1, userId);
	           
            
	            rs = ps.executeQuery();
	            if (rs.next()) {
	            	return new loginrole(rs.getInt("UserId"), rs.getString("UserName"),rs.getString("Role"),rs.getBoolean("IsLogined"));
	            }
        
            }
         catch (SQLException e) {
            e.printStackTrace();
        } finally {
        	DBUtil.closeAllConnection(cn, ps, rs);
        }
		return null;
		
	}
	public static void isactive(int userId) {
		Connection cn = DBUtil.createConnection();
        PreparedStatement ps = null;
        
        ResultSet rs = null;
        try {
        		ps = cn.prepareStatement("update users set IsLogined=?  WHERE userid = ?");
	            ps.setInt(2, userId);
	            ps.setBoolean(1, true);
	            ps.executeUpdate();
            }
         catch (SQLException e) {
            e.printStackTrace();
        } finally {
        	DBUtil.closeAllConnection(cn, ps, rs);
        }
		
	}

	public Users findByUsername(String username) {
		// TODO Auto-generated method stub
		Connection con= DBUtil.createConnection();
		PreparedStatement ps=null;
		ResultSet rs=null;
		try {
		 ps=con.prepareStatement("select * from users where username= ?");
		ps.setString(1, username);
		 rs =ps.executeQuery();
		if(rs.next()) {
			int id=rs.getInt(1);
			String usernames=rs.getString(2);
			String password=rs.getString(3);
			String role=rs.getString(4);
			Users users=new Users(id, usernames, password, role);
			return users;
		}
		}catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}

		DBUtil.closeAllConnection(con,ps==null? null:ps, rs==null?null:rs);
		return null;
	}
}
