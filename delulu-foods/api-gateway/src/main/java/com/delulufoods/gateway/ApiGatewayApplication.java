package com.delulufoods.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway - The single entry point for all client requests.
 * Responsibilities:
 *  - Route requests to the correct microservice
 *  - Validate JWT tokens before forwarding
 *  - Handle cross-cutting concerns (logging, rate limiting, CORS)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
