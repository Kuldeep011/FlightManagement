package com.ams.easygo.auth.dto.auth;

import com.ams.easygo.auth.entity.enums.Role;

public record AuthResponse(
    String token,
    String tokenType,
    long expiresInMs,
    Long userId,
    String userName,
    Role role
) {}
