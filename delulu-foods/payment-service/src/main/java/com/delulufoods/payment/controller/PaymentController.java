package com.delulufoods.payment.controller;

import com.delulufoods.payment.dto.request.InitiatePaymentRequest;
import com.delulufoods.payment.dto.request.WebhookRequest;
import com.delulufoods.payment.dto.response.ApiResponse;
import com.delulufoods.payment.dto.response.PaymentResponse;
import com.delulufoods.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Payment operations.
 *
 * Base URL: /api/v1/payments
 *
 * POST   /initiate                  - Initiate payment for an order
 * POST   /webhook                   - Payment gateway webhook callback (public)
 * POST   /refund/{orderId}          - Refund a payment (admin)
 * GET    /order/{orderId}           - Get all transactions for an order
 * GET    /my-payments               - Customer payment history
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @Valid @RequestBody InitiatePaymentRequest request) {

        PaymentResponse response = paymentService.initiatePayment(customerId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated.", response));
    }

    // Webhook is called by payment gateway - no auth header required
    @PostMapping("/webhook")
    public ResponseEntity<ApiResponse<PaymentResponse>> webhook(
            @RequestBody WebhookRequest request) {

        PaymentResponse response = paymentService.handleWebhook(request);
        return ResponseEntity.ok(ApiResponse.success("Webhook processed.", response));
    }

    @PostMapping("/refund/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> refund(
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long orderId) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can process refunds.", 403));
        }
        return ResponseEntity.ok(ApiResponse.success("Refund processed.",
                paymentService.refundPayment(orderId)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getOrderPayments(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(ApiResponse.success("Payment history for order.",
                paymentService.getOrderPayments(orderId)));
    }

    @GetMapping("/my-payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments(
            @RequestHeader("X-Delulu-User-Id") Long customerId) {

        return ResponseEntity.ok(ApiResponse.success("Your payment history.",
                paymentService.getCustomerPayments(customerId)));
    }
}
