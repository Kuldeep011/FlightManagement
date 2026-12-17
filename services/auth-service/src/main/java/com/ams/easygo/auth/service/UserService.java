package com.ams.easygo.auth.service;

import com.ams.easygo.auth.dto.auth.*;
import com.ams.easygo.auth.entity.User;
import com.ams.easygo.auth.entity.enums.Role;
import com.ams.easygo.auth.exception.DuplicateResourceException;
import com.ams.easygo.auth.exception.ResourceNotFoundException;
import com.ams.easygo.auth.repository.UserRepository;
import com.ams.easygo.auth.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedUsername = request.userName().trim();
        String normalizedEmail = request.emailId().trim().toLowerCase();

        if (userRepository.existsByUserName(normalizedUsername)) {
            throw new DuplicateResourceException("Username already taken: " + normalizedUsername);
        }
        if (userRepository.existsByEmailId(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }

        User user = new User();
        user.setUserName(normalizedUsername);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);
        user.setCustomerCategory(request.customerCategory());
        user.setPhone(request.phone());
        user.setEmailId(normalizedEmail);
        user.setAddress1(request.address1());
        user.setAddress2(request.address2());
        user.setCity(request.city());
        user.setState(request.state());
        user.setCountry(request.country());
        user.setZipCode(request.zipCode());
        user.setDob(request.dob());
        user.setLogined(false);

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));

        User user = userRepository.findByUserName(request.username().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.username()));

        user.setLogined(true);
        userRepository.save(user);

        String token = jwtService.generateToken(
                user.getUserId(), user.getUserName(), user.getRole().name(), user.getTokenVersion());

        return new AuthResponse(
                token, "Bearer", jwtService.getExpirationMs(),
                user.getUserId(), user.getUserName(), user.getRole());
    }

    @Transactional
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setLogined(false);
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    @Transactional(readOnly = true)
    public Long getUserIdByUsername(String username) {
        return userRepository.findByUserName(username.trim())
                .map(User::getUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UserProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        String normalizedEmail = request.emailId().trim().toLowerCase();
        if (!user.getEmailId().equalsIgnoreCase(normalizedEmail)
                && userRepository.existsByEmailId(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }

        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        user.setCustomerCategory(request.customerCategory());
        user.setPhone(request.phone());
        user.setEmailId(normalizedEmail);
        user.setAddress1(request.address1());
        user.setAddress2(request.address2());
        user.setCity(request.city());
        user.setState(request.state());
        user.setCountry(request.country());
        user.setZipCode(request.zipCode());
        user.setDob(request.dob());

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        userRepository.delete(user);
    }
}
