package com.ams.easygo.dto.auth;

import com.ams.easygo.entity.enums.Role;

public record AuthResponse(
    String token,
    String tokenType,
    long expiresInMs,
    Long userId,
    String userName,
    Role role
) {}
