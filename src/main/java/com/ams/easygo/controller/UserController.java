package com.ams.easygo.controller;

import com.ams.easygo.dto.auth.UserProfileUpdateRequest;
import com.ams.easygo.dto.auth.UserResponse;
import com.ams.easygo.dto.common.ApiResponse;
import com.ams.easygo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Users", description = "User profile management")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{username}/id")
    @Operation(summary = "Get user ID by username")
    public ResponseEntity<ApiResponse<Long>> getUserId(@PathVariable String username) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserIdByUsername(username)));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UserProfileUpdateRequest request) {
        return ResponseEntity.ok(
                ApiResponse.ok("User profile updated successfully", userService.updateProfile(userId, request)));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete user account")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.message("User deleted successfully"));
    }
}
