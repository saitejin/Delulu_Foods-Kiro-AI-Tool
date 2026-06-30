package com.delulufoods.gateway.filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

/**
 * Determines whether an incoming request targets a public (open) endpoint
 * that does not require JWT authentication.
 */
@Component
public class RouteValidator {

    /**
     * List of URL patterns that are publicly accessible without a JWT.
     * Add new public routes here as the application grows.
     */
    public static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/api/v1/auth/signup",
            "/api/v1/auth/login",
            "/api/v1/auth/refresh-token",
            "/api/v1/auth/forgot-password",
            "/api/v1/auth/reset-password",
            "/api/v1/restaurants/browse",
            "/api/v1/restaurants/search",
            "/api/v1/menus/public",
            "/actuator",
            "/fallback"
    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> OPEN_API_ENDPOINTS.stream()
                    .noneMatch(uri -> request.getURI().getPath().contains(uri));

    /**
     * Returns true if the request targets a public endpoint (no auth needed).
     */
    public boolean isOpenEndpoint(ServerHttpRequest request) {
        return OPEN_API_ENDPOINTS.stream()
                .anyMatch(uri -> request.getURI().getPath().startsWith(uri));
    }
}
