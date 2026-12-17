package com.ams.easygo.booking.security;

public record AuthPrincipal(Long userId, String username, String role) {
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
