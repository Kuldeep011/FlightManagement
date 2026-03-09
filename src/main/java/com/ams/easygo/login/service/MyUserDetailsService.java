package com.ams.easygo.login.service;


import com.ams.easygo.login.bean.UserPrinciple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ams.easygo.login.dao.UserloginDAO;
//import com.ems.dao.UserDao;
//import com.ems.model.UserPrinciple;
//import com.ems.model.Users;
import  com.ams.easygo.login.bean.Users;
@Service
public class MyUserDetailsService implements UserDetailsService{
   
	@Autowired
	UserloginDAO repo;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		Users user=repo.findByUsername(username);
		if(user==null) {
			System.out.println("User Not Found");
			throw new UsernameNotFoundException("User Not Found");
		}
		return new UserPrinciple(user);
	}

}
