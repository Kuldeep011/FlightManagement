package com.ams.easygo.login.controller;



import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ams.easygo.login.bean.Customer;
import  com.ams.easygo.login.bean.Users;
import com.ams.easygo.login.service.UserService;
//import com.ams.easygo.login.service.loginService;
//import com.ems.model.Users;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class logincontroller {
	
	@Autowired
	UserService service;
	
//	@PostMapping("/login")
//	public String login(@RequestBody Customer cus) {
//		System.out.println( cus.getUserId()  + cus.getPassword());
//		return service.handleSignIn(cus.getUserId(),cus.getPassword());
////		return service.handleSignIn(20001,"Kunal123");
////		return service.handleSignIn(20202,"abc123");
////		return "hello";
//		 
//		
//	}
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Users user) {
		System.out.println(user.getUsername()+"u:p"+user.getPassword());
	    String token = service.verify(user);
	    if (!token.equals("fail")) {
	    	Map<String ,String> map=new HashMap<>();
	    	map.put("token", token);
//	    	map.put("role", "ADMIN");
	        return ResponseEntity.ok(map);
	    } else {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
	    }
//		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
	}
}
