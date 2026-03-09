package com.ams.easygo.login.service;

import org.springframework.stereotype.Service;

import com.ams.easygo.login.dao.UserLogoutDAO;
import com.ams.easygo.login.dao.UserloginDAO;
@Service
public class logoutService {

	public int handleSignOut(int userId) {
		System.out.println("hello logout");
        return UserLogoutDAO.getUserLogout(userId);
		
	}

	

}
