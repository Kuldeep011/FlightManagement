package com.ams.easygo.auth.controller;

import com.ams.easygo.auth.dto.auth.UserProfileUpdateRequest;
import com.ams.easygo.auth.dto.auth.UserResponse;
import com.ams.easygo.auth.dto.common.ApiResponse;
import com.ams.easygo.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/v1/users/profile/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(userId)));
    }

    @PutMapping("/api/v1/users/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @PathVariable Long userId, @Valid @RequestBody UserProfileUpdateRequest request) {
        return ResponseEntity.ok(
                ApiResponse.ok("User profile updated successfully", userService.updateProfile(userId, request)));
    }

    @DeleteMapping("/api/v1/users/{userId}")
    @PreAuthorize("#userId == authentication.principal.userId or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.message("User deleted successfully"));
    }

    @GetMapping("/internal/users/{userId}")
    public UserResponse getUserInternal(@PathVariable Long userId) {
        return userService.getUserById(userId);
    }
}
