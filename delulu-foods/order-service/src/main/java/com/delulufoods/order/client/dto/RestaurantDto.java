package com.delulufoods.order.client.dto;

import lombok.Data;

/**
 * DTO for receiving restaurant data from restaurant-service via Feign.
 */
@Data
public class RestaurantDto {
    private Long id;
    private String name;
    private String status;
    private Double minimumOrderValue;
    private Double deliveryFee;
    private Boolean isCurrentlyOpen;
}
