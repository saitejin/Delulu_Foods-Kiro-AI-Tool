package com.delulufoods.order.client;

import com.delulufoods.order.client.dto.MenuItemDto;
import com.delulufoods.order.client.dto.RestaurantDto;
import com.delulufoods.order.exception.OrderException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Fallback implementation when restaurant-service is unavailable.
 * Returns graceful failures instead of raw Feign exceptions.
 */
@Component
public class RestaurantClientFallback implements RestaurantClient {

    @Override
    public RestaurantDto getRestaurant(Long restaurantId) {
        throw new OrderException(
            "Restaurant service is temporarily unavailable. Please try again shortly.",
            HttpStatus.SERVICE_UNAVAILABLE
        );
    }

    @Override
    public MenuItemDto getMenuItem(Long itemId) {
        throw new OrderException(
            "Could not fetch menu item details. Please try again shortly.",
            HttpStatus.SERVICE_UNAVAILABLE
        );
    }
}
