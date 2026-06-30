package com.delulufoods.order.dto.response;

import com.delulufoods.order.entity.FoodOrder;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private Long customerId;
    private Long restaurantId;
    private String restaurantName;
    private List<OrderItemResponse> orderItems;
    private String deliveryAddressLine;
    private String deliveryCity;
    private String deliveryPincode;
    private Double itemsTotal;
    private Double deliveryFee;
    private Double platformFee;
    private Double taxAmount;
    private Double discountAmount;
    private Double finalAmount;
    private FoodOrder.OrderStatus status;
    private FoodOrder.PaymentMethod paymentMethod;
    private FoodOrder.PaymentStatus paymentStatus;
    private String paymentTransactionId;
    private Long deliveryAgentId;
    private String deliveryAgentName;
    private LocalDateTime estimatedDeliveryAt;
    private LocalDateTime actualDeliveryAt;
    private String cookingInstructions;
    private String cancellationReason;
    private Boolean isRated;
    private LocalDateTime createdAt;
}
