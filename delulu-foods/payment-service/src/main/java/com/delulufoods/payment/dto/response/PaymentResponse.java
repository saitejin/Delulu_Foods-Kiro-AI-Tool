package com.delulufoods.payment.dto.response;

import com.delulufoods.payment.entity.PaymentTransaction;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class PaymentResponse {
    private Long id;
    private String transactionId;
    private Long orderId;
    private Long customerId;
    private Double amount;
    private PaymentTransaction.PaymentMethod method;
    private PaymentTransaction.PaymentStatus status;
    private String gatewayTransactionRef;
    private String gatewayName;
    private String failureReason;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    // Checkout URL returned by gateway (for online payments)
    private String checkoutUrl;
}
