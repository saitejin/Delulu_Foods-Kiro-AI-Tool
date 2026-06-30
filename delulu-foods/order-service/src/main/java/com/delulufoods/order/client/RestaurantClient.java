package com.delulufoods.order.client;

import com.delulufoods.order.client.dto.MenuItemDto;
import com.delulufoods.order.client.dto.RestaurantDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for calling the restaurant-service.
 * Service discovery (Eureka) resolves "restaurant-service" to the actual host:port.
 */
@FeignClient(name = "restaurant-service", fallback = RestaurantClientFallback.class)
public interface RestaurantClient {

    @GetMapping("/api/v1/restaurants/{restaurantId}")
    RestaurantDto getRestaurant(@PathVariable Long restaurantId);

    @GetMapping("/api/v1/menus/internal/items/{itemId}")
    MenuItemDto getMenuItem(@PathVariable Long itemId);
}
