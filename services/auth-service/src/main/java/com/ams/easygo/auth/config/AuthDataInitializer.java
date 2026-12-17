package com.ams.easygo.auth.config;

import com.ams.easygo.auth.entity.User;
import com.ams.easygo.auth.entity.enums.CustomerCategory;
import com.ams.easygo.auth.entity.enums.Role;
import com.ams.easygo.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile({"dev", "local", "default"})
public class AuthDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthDataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!userRepository.existsByUserName("admin")) {
            User admin = new User();
            admin.setUserName("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setPhone(9999999999L);
            admin.setEmailId("admin@easygo.com");
            admin.setCity("New Delhi");
            admin.setCountry("India");
            userRepository.save(admin);
        }
        if (!userRepository.existsByUserName("demo_user")) {
            User customer = new User();
            customer.setUserName("demo_user");
            customer.setPassword(passwordEncoder.encode("demo123"));
            customer.setRole(Role.CUSTOMER);
            customer.setCustomerCategory(CustomerCategory.GOLD);
            customer.setPhone(9876543210L);
            customer.setEmailId("demo@easygo.com");
            customer.setCity("Mumbai");
            customer.setCountry("India");
            userRepository.save(customer);
        }
    }
}
