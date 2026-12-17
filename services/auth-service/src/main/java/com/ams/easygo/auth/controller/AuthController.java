package com.ams.easygo.auth.controller;

import com.ams.easygo.auth.dto.auth.AuthResponse;
import com.ams.easygo.auth.dto.auth.LoginRequest;
import com.ams.easygo.auth.dto.auth.RegisterRequest;
import com.ams.easygo.auth.dto.auth.UserResponse;
import com.ams.easygo.auth.dto.common.ApiResponse;
import com.ams.easygo.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Customer registered successfully", userService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Login successful", userService.login(request)));
    }

    @PostMapping("/logout/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> logout(@PathVariable Long userId) {
        userService.logout(userId);
        return ResponseEntity.ok(ApiResponse.message("Logout successful"));
    }
}
