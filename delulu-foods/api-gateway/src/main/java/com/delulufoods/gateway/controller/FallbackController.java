package com.delulufoods.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Fallback controller for circuit breaker responses.
 * When a downstream service is unavailable, the gateway forwards here
 * instead of returning a raw connection error to the client.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/auth")
    public ResponseEntity<Map<String, Object>> authFallback() {
        return buildFallbackResponse("Auth service is currently unavailable. Please try again shortly.");
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> userFallback() {
        return buildFallbackResponse("User service is temporarily down. Please try again later.");
    }

    @GetMapping("/restaurant")
    public ResponseEntity<Map<String, Object>> restaurantFallback() {
        return buildFallbackResponse("Restaurant service is temporarily unavailable.");
    }

    @GetMapping("/order")
    public ResponseEntity<Map<String, Object>> orderFallback() {
        return buildFallbackResponse("Order service is temporarily unavailable. Your cart is safe.");
    }

    @GetMapping("/delivery")
    public ResponseEntity<Map<String, Object>> deliveryFallback() {
        return buildFallbackResponse("Delivery tracking is temporarily unavailable.");
    }

    @GetMapping("/payment")
    public ResponseEntity<Map<String, Object>> paymentFallback() {
        return buildFallbackResponse("Payment service is temporarily unavailable. No charges have been made.");
    }

    private ResponseEntity<Map<String, Object>> buildFallbackResponse(String message) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "success", false,
                        "statusCode", 503,
                        "message", message
                ));
    }
}
