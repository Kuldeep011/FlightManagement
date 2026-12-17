package com.ams.easygo.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GatewayRateLimitAndTraceFilter implements GlobalFilter, Ordered {

    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
    private static final long CAPACITY = 120;
    private static final long REFILL_DURATION_NANOS = 60_000_000_000L;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestId = exchange.getRequest().getHeaders().getFirst("X-Request-ID");
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }
        final String traceId = requestId;
        exchange.getResponse().getHeaders().set("X-Request-ID", traceId);

        String clientIp = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                : "unknown";

        if (buckets.size() > 10_000) {
            buckets.clear();
        }
        TokenBucket bucket = buckets.computeIfAbsent(clientIp, k -> new TokenBucket(CAPACITY, REFILL_DURATION_NANOS));
        long remaining = bucket.tryConsume();
        exchange.getResponse().getHeaders().set("X-RateLimit-Limit", String.valueOf(CAPACITY));

        if (remaining < 0) {
            exchange.getResponse().getHeaders().set("X-RateLimit-Remaining", "0");
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            byte[] body = ("{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded\",\"requestId\":\"" + traceId + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
            return exchange.getResponse().writeWith(
                    Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
        }

        exchange.getResponse().getHeaders().set("X-RateLimit-Remaining", String.valueOf(remaining));
        return chain.filter(exchange.mutate()
                .request(r -> r.header("X-Request-ID", traceId))
                .build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private static final class TokenBucket {
        private final long capacity;
        private final double refillRatePerNano;
        private double tokens;
        private long lastRefillNanos;

        TokenBucket(long capacity, long refillDurationNanos) {
            this.capacity = capacity;
            this.refillRatePerNano = (double) capacity / refillDurationNanos;
            this.tokens = capacity;
            this.lastRefillNanos = System.nanoTime();
        }

        synchronized long tryConsume() {
            long now = System.nanoTime();
            long elapsed = Math.max(0L, now - lastRefillNanos);
            tokens = Math.min(capacity, tokens + elapsed * refillRatePerNano);
            lastRefillNanos = now;
            if (tokens >= 1.0) {
                tokens -= 1.0;
                return (long) Math.floor(tokens);
            }
            return -1L;
        }
    }
}
