package com.delulufoods.order.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemResponse {
    private Long menuItemId;
    private String itemName;
    private Double priceAtOrderTime;
    private Integer quantity;
    private Double itemTotal;
    private String imageUrl;
    private String foodType;
}
