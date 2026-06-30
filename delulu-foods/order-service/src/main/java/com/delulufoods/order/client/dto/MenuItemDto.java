package com.delulufoods.order.client.dto;

import lombok.Data;

/**
 * DTO for receiving menu item data from restaurant-service via Feign.
 */
@Data
public class MenuItemDto {
    private Long id;
    private String name;
    private Double price;
    private Double discountedPrice;
    private Double effectivePrice;
    private String imageUrl;
    private String foodType;
    private Boolean isAvailable;
    private Long restaurantId;
}
