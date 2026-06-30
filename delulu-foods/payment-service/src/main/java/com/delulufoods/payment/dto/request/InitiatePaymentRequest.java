package com.delulufoods.payment.dto.request;

import com.delulufoods.payment.entity.PaymentTransaction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InitiatePaymentRequest {

    @NotNull
    private Long orderId;

    @NotNull
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    private Double amount;

    @NotNull
    private PaymentTransaction.PaymentMethod method;
}
