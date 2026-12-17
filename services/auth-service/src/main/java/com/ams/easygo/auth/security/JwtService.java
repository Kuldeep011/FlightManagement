package com.ams.easygo.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    public String generateToken(Long userId, String username, String role, int tokenVersion) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(Map.of("uid", userId, "role", role, "tv", tokenVersion))
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public long getExpirationMs() { return expirationMs; }
    public String extractUsername(String token) { return extractClaim(token, Claims::getSubject); }
    public Integer extractTokenVersion(String token) { return extractClaim(token, c -> c.get("tv", Integer.class)); }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        if (!username.equals(userDetails.getUsername()) || extractClaim(token, Claims::getExpiration).before(new Date())) {
            return false;
        }
        if (userDetails instanceof UserPrincipal principal) {
            Integer tv = extractTokenVersion(token);
            return tv != null && tv == principal.getTokenVersion();
        }
        return true;
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
        return resolver.apply(claims);
    }
}
