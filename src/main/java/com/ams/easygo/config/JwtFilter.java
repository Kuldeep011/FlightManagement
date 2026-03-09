package com.ams.easygo.config;
import  com.ams.easygo.login.bean.Users;
import java.io.IOException;

//import org.apache.catalina.core.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.ams.easygo.login.service.JWTService;
import com.ams.easygo.login.service.MyUserDetailsService;
@Component
public class JwtFilter extends OncePerRequestFilter {
	@Autowired
    private JWTService service;
	
	@Autowired
	ApplicationContext context;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
//		Bearer fhfhdhgjhkiyjfgfdgdhfh
		System.out.println("filtering started");
		String authHeader=request.getHeader("Authorization");
		System.out.println(authHeader);
		// TODO Auto-generated method stub
		String token=null;
		String username=null;
		
		if(authHeader!=null && authHeader.startsWith("Bearer ")) {
			token=authHeader.substring(7);
			username=service.extractUserName(token);
		}
		System.out.println("filtering");
		if(username!=null && SecurityContextHolder.getContext().getAuthentication()==null) {
			UserDetails userDetails=context.getBean(MyUserDetailsService.class).loadUserByUsername(username);
			if(service.validateToken(token,userDetails)) {
				UsernamePasswordAuthenticationToken authToken=
						new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
			authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authToken);			
			}
		}
		filterChain.doFilter(request, response);
		
	}

}
