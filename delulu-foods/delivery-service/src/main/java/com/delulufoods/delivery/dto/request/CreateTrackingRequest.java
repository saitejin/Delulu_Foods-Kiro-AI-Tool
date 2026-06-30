package com.delulufoods.delivery.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTrackingRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    private Double destinationLatitude;
    private Double destinationLongitude;

    @NotBlank(message = "Destination address is required")
    private String destinationAddress;
}
