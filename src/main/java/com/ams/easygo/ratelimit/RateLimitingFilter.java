package com.ams.easygo.ratelimit;

import com.ams.easygo.exception.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
    private final long capacity;
    private final long refillTokens;
    private final long refillDurationNanos;
    private final ObjectMapper objectMapper;

    public RateLimitingFilter(
            @Value("${app.rate-limit.capacity:100}") long capacity,
            @Value("${app.rate-limit.refill-tokens:100}") long refillTokens,
            @Value("${app.rate-limit.refill-duration-seconds:60}") long refillDurationSeconds,
            ObjectMapper objectMapper) {
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillDurationNanos = Math.max(1L, refillDurationSeconds) * 1_000_000_000L;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") || path.equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String clientKey = resolveClientKey(request);
        if (buckets.size() > 10_000) {
            buckets.clear();
        }
        TokenBucket bucket = buckets.computeIfAbsent(
                clientKey, k -> new TokenBucket(capacity, refillTokens, refillDurationNanos));

        TokenBucket.ConsumptionResult result = bucket.tryConsume();
        response.setHeader("X-RateLimit-Limit", String.valueOf(capacity));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remainingTokens()));

        if (result.consumed()) {
            filterChain.doFilter(request, response);
            return;
        }

        long waitSeconds = Math.max(1L, (result.nanosToWait() + 999_999_999L) / 1_000_000_000L);
        response.setHeader("Retry-After", String.valueOf(waitSeconds));
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ApiErrorResponse error = ApiErrorResponse.of(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                "Rate limit exceeded. Please retry after " + waitSeconds + " seconds.",
                request.getRequestURI()
        );
        objectMapper.writeValue(response.getWriter(), error);
    }

    private String resolveClientKey(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static final class TokenBucket {
        private final long capacity;
        private final double refillRatePerNano;
        private double tokens;
        private long lastRefillNanos;

        TokenBucket(long capacity, long refillTokens, long refillDurationNanos) {
            this.capacity = capacity;
            this.refillRatePerNano = (double) refillTokens / refillDurationNanos;
            this.tokens = capacity;
            this.lastRefillNanos = System.nanoTime();
        }

        synchronized ConsumptionResult tryConsume() {
            long now = System.nanoTime();
            long elapsed = Math.max(0L, now - lastRefillNanos);
            tokens = Math.min(capacity, tokens + elapsed * refillRatePerNano);
            lastRefillNanos = now;

            if (tokens >= 1.0) {
                tokens -= 1.0;
                return new ConsumptionResult(true, (long) Math.floor(tokens), 0L);
            }
            long nanosToWait = (long) Math.ceil((1.0 - tokens) / refillRatePerNano);
            return new ConsumptionResult(false, 0L, nanosToWait);
        }

        record ConsumptionResult(boolean consumed, long remainingTokens, long nanosToWait) {}
    }
}
