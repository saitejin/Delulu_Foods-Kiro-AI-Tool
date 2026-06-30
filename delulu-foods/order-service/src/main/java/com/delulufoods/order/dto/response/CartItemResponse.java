package com.delulufoods.order.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItemResponse {
    private Long cartItemId;
    private Long menuItemId;
    private String itemName;
    private Double originalPrice;
    private Double effectivePrice;
    private Integer quantity;
    private Double itemTotal;
    private String imageUrl;
    private String foodType;
}
