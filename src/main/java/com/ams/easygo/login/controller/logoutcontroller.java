package com.ams.easygo.login.controller;

//import org.apache.derby.iapi.error.PublicAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.login.service.loginService;
import com.ams.easygo.login.service.logoutService;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class logoutcontroller {
	@Autowired
	logoutService service;
	
	@GetMapping("/logout/{userId}")
	public int logout(@PathVariable("userId") String userId) {
		return service.handleSignOut(Integer.parseInt(userId));
	}
	

}
