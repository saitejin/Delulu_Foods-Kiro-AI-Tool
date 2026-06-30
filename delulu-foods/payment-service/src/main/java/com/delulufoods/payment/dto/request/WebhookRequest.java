package com.delulufoods.payment.dto.request;

import lombok.Data;

/**
 * Payload received from payment gateway webhook (Razorpay-style).
 * In production, verify the webhook signature before processing.
 */
@Data
public class WebhookRequest {
    private String gatewayTransactionRef;
    private String internalTransactionId;
    private String status;          // "SUCCESS" or "FAILED"
    private String failureReason;
}
