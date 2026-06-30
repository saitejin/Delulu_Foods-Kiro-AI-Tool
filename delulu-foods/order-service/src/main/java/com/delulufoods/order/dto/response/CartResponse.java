package com.delulufoods.order.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CartResponse {
    private Long cartId;
    private Long customerId;
    private Long restaurantId;
    private String restaurantName;
    private List<CartItemResponse> items;
    private Double subtotal;
    private Double deliveryFee;
    private Double platformFee;
    private Double taxAmount;
    private Double totalAmount;
    private int totalItemCount;
}
