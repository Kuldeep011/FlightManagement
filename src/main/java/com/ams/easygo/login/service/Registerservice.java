package com.ams.easygo.login.service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.login.bean.acknow;
import com.ams.easygo.login.dao.userregisterDAO;
import com.ams.easygo.util.PasswordUtil;
import com.google.gson.Gson;



@Service
public class Registerservice {
	@Autowired
	PasswordUtil pwPasswordUtil;
    public void getCustomerDetails(String UserName,String Password,String CustomerCategory,long Phone,String EmailId,String Address1,String Address2,String City,String State,String Country,long ZipCode,Date date ) {
        Customer customer = new Customer();
        customer.setUserName(UserName);
        customer.setPassword(pwPasswordUtil.hashPassword(Password));
        customer.setPhone(Phone);
        customer.setEmailId(EmailId);
        customer.setAddress1(Address1);
        customer.setAddress2(Address2);
        customer.setCity(City);
        customer.setState(State);
        customer.setUserCategory(CustomerCategory);
        customer.setCountry(Country);     
        customer.setZipCode(ZipCode);
        Date dateStr =date;
//        Date dob = null;
//        try {
//            dob = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
//        } catch (ParseException e) {
//            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
//           
//        }
        customer.setDob(dateStr);
        customer.setRole("Customer");
        customer.setLogined(false);
        
        userregisterDAO.createCustomer(customer);
    }
    public String acknowService(String email){
    	acknow ac= userregisterDAO.getUserIdByCustomer(email);
    	System.out.println(ac);
    	Gson gson = new Gson();
    	String responce= gson.toJson(ac);
    	return responce;
    	 
    }
}
