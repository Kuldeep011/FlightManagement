package com.ams.easygo.login.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.login.service.Registerservice;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class Registercontroller {
@Autowired
Registerservice service;

@PostMapping("/register")
 public String newRegistration(@RequestBody Customer cus ) {
//	@RequestBody String  UserName,String Password,String CustomerCategory,long Phone,String EmailId,String Address1,String Address2,String City,String State,String Country,long ZipCode,String dob
	service.getCustomerDetails(cus.getUserName(),cus.getPassword(), cus.getUserCategory(), cus.getPhone(), cus.getEmailId(), cus.getAddress1(), cus.getAddress2(), cus.getCity(), cus.getState(), cus.getCountry(), cus.getZipCode(), cus.getDob());
	//service.getCustomerDetails("abc", "abc123", "Gold", 751006 , "abc@gmail.com", "blr", "blr", "blr", "blr", "blr", 226028, "2002-08-15");
	return service.acknowService(cus.getEmailId());

	 
 }
}
