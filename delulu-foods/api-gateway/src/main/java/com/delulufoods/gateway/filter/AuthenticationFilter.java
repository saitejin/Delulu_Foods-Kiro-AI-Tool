package com.delulufoods.gateway.filter;

import com.delulufoods.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Gateway-level JWT Authentication Filter.
 * Validates JWT on every protected route and forwards user identity as headers.
 */
@Slf4j
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JwtUtil jwtUtil;
    private final RouteValidator routeValidator;

    // Single constructor — Spring injects both dependencies
    public AuthenticationFilter(JwtUtil jwtUtil, RouteValidator routeValidator) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
        this.routeValidator = routeValidator;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Skip auth for public endpoints
            if (routeValidator.isOpenEndpoint(request)) {
                return chain.filter(exchange);
            }

            // Check Authorization header presence
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                log.warn("Missing Authorization header for: {}", request.getPath());
                return onAuthError(exchange, "Authorization header is missing");
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onAuthError(exchange, "Invalid Authorization format. Use: Bearer <token>");
            }

            String token = authHeader.substring(7);

            try {
                jwtUtil.validateToken(token);

                String userId    = jwtUtil.extractUserId(token);
                String userEmail = jwtUtil.extractEmail(token);
                String userRole  = jwtUtil.extractRole(token);

                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-Delulu-User-Id",    userId)
                        .header("X-Delulu-User-Email", userEmail)
                        .header("X-Delulu-User-Role",  userRole)
                        .build();

                log.debug("Authenticated: userId={}, role={}, path={}", userId, userRole, request.getPath());
                return chain.filter(exchange.mutate().request(mutatedRequest).build());

            } catch (Exception ex) {
                log.error("JWT validation failed: {}", ex.getMessage());
                return onAuthError(exchange, "Invalid or expired token");
            }
        };
    }

    private Mono<Void> onAuthError(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        String body = "{\"success\":false,\"message\":\"%s\",\"statusCode\":401}".formatted(message);
        var buffer = response.bufferFactory().wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Required by AbstractGatewayFilterFactory
    }
}
