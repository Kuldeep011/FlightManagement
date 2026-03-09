package com.ams.easygo.config;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
//import java.beans.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.NoOpPasswordEncoder;
//import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


@Configuration
@EnableWebSecurity
public class SecurityConfig {
	@Autowired
	UserDetailsService userDetailsService;
	@Autowired
	private JwtFilter jwtFilter;
   @Bean
   public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	  
//	  return http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
	   return http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
			  .csrf(customizer->customizer.disable())
	   .authorizeHttpRequests(request->request
			   .requestMatchers("/register","/login","/acknowledge","/home").permitAll()
//			   .requestMatchers("/admin/**").hasRole("ADMIN")
			   .anyRequest().authenticated())
//	   .formLogin(Customizer.withDefaults())
	   .httpBasic(Customizer.withDefaults())
	   .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	   .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
	   .build();   
	   }
   @Bean
   public CorsConfigurationSource corsConfigurationSource() {
       CorsConfiguration config = new CorsConfiguration();
       config.setAllowedOrigins(List.of("http://localhost:4200"));
       
       config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
       config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
       config.setAllowCredentials(true);

       UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
       source.registerCorsConfiguration("/**", config);
       return source;
   }
//   @Bean
//   public UserDetailsService userDetailsService() {
//	   UserDetails user1= User.withDefaultPasswordEncoder().username("abhi")
//			   .password("abhi")
//			   .roles("USER")
//			   .build();
//	   UserDetails user2= User.withDefaultPasswordEncoder().username("ravi")
//			   .password("ravi")
//			   .roles("ADMIN")
//			   .build();
//	   return new InMemoryUserDetailsManager(user1,user2);
//   }
   
   @Bean
   public AuthenticationProvider authenticationProvider() {
	   DaoAuthenticationProvider provider=new DaoAuthenticationProvider();
	   provider.setPasswordEncoder(new BCryptPasswordEncoder(10));
	   provider.setUserDetailsService(userDetailsService);
	   return  provider;
   }
   
   
   @Bean
   public AuthenticationManager autentAuthenticationManager(AuthenticationConfiguration config) throws Exception {
	   
	   
	   
	   return config.getAuthenticationManager();
   }

}
