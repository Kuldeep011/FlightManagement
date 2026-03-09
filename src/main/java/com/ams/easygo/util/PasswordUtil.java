package com.ams.easygo.util;

import org.springframework.security.crypto.bcrypt.BCrypt;
//import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;
@Component
public class PasswordUtil {
	public  String hashPassword(String plainPassword) {
		return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
	}
	public static  boolean checkPassword(String plainPassword,String hashedPassword) {
		return BCrypt.checkpw(plainPassword, hashedPassword);
	}
	
}
