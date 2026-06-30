package com.delulufoods.order.dto.request;

import com.delulufoods.order.entity.FoodOrder;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {

    @NotNull(message = "New status is required")
    private FoodOrder.OrderStatus status;

    private String cancellationReason;
}
