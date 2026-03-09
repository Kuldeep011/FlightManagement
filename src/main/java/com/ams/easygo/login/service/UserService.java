package com.ams.easygo.login.service;
import  com.ams.easygo.login.bean.Users;
import com.ams.easygo.login.dao.UserloginDAO;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
	@Autowired
	AuthenticationManager authManager;
	
	@Autowired
	JWTService jwtService;
	private BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(10);
	@Autowired
	UserloginDAO dao;
//	public void changePassword(Users user) {
	
//	public Users changePassword(Users user) {
//		user.setPassword(encoder.encode(user.getPassword()));
//		dao.changePassword(user);
//		return user;
//	}
	
	

	public String verify(Users user) {
		// TODO Auto-generated method stub
		Authentication authentication=authManager
				.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(),user.getPassword()));
		if(authentication.isAuthenticated())return jwtService.generateToken(user.getUsername(),dao.findByUsername(user.getUsername()).getRole());
		return "fail";
	}
	
	
	


	
}
