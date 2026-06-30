package com.delulufoods.order.dto.request;

import com.delulufoods.order.entity.FoodOrder;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PlaceOrderRequest {

    @NotNull(message = "Delivery address ID is required")
    private Long deliveryAddressId;

    @NotNull(message = "Payment method is required")
    private FoodOrder.PaymentMethod paymentMethod;

    private String couponCode;

    private String cookingInstructions;

    // Set to true to use wallet balance for partial/full payment
    private Boolean useWallet = false;
}
