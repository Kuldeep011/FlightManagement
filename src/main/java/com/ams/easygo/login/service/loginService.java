package com.ams.easygo.login.service;

import org.springframework.stereotype.Service;

import com.ams.easygo.login.bean.acknow;
import com.ams.easygo.login.bean.loginrole;
import com.ams.easygo.login.dao.UserloginDAO;
import com.ams.easygo.login.dao.userregisterDAO;
import com.google.gson.Gson;
@Service
public class loginService {
	public  String handleSignIn(int Userid,String Password) {
                int userId = Userid;
                String password = Password;
//                System.out.println(userId + Password);
                int role = UserloginDAO.getUserByCredentials(userId, password);

                if (role == 1) {
                    System.out.println("Admin Sign-in successful!");
                    UserloginDAO.isactive(userId);
                    loginrole name= UserloginDAO.getUserByName(userId);
                    Gson gson=new Gson();
                    String response =gson.toJson(name);
                    System.out.println(response);
                    return response;
                   //adminController.handleAdminMenu();
                }else if(role==2) {
                    System.out.println("Customer Sign-in successful!");
                    UserloginDAO.isactive(userId);
                    loginrole name = UserloginDAO.getUserByName(userId);
                    System.out.println(name);
                    Gson gson=new Gson();
                    String response =gson.toJson(name);
                    return response;
                    //customerController.handleCustomerMenu(userId);
                }else {
                	System.out.println("hello");
				return "Sorry Incorrect Password";
                }
                
        }
        
    }

	    

