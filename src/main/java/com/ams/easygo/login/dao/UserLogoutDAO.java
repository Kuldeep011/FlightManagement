package com.ams.easygo.login.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties.Authentication.Pem;
import org.springframework.stereotype.Repository;

import com.ams.easygo.util.DBUtil;
import com.ams.easygo.util.PasswordUtil;
@Repository
public class UserLogoutDAO {
public static int getUserLogout(int userId ) {
		
		Connection cn = DBUtil.createConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
        	boolean aa = false;
            	ps = cn.prepareStatement("update  Users set IsLogined=? WHERE userid = ?");
	            ps.setInt(2, userId);
	            ps.setBoolean(1, aa);
            
	            int a=ps.executeUpdate();
	            if(a>0) {
	            	return 1;
	            }else {
					return 0;
				}
	            
            }
         catch (SQLException e) {
            e.printStackTrace();
        } finally {
        	DBUtil.closeAllConnection(cn, ps, rs);
        }
		return userId;
       
	}
}

 
