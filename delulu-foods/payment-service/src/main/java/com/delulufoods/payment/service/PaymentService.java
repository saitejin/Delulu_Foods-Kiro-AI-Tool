package com.delulufoods.payment.service;

import com.delulufoods.payment.dto.request.InitiatePaymentRequest;
import com.delulufoods.payment.dto.request.WebhookRequest;
import com.delulufoods.payment.dto.response.PaymentResponse;
import com.delulufoods.payment.entity.PaymentTransaction;
import com.delulufoods.payment.exception.PaymentException;
import com.delulufoods.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentTransactionRepository paymentRepo;
    private static final AtomicLong payCounter = new AtomicLong(0);

    // ─── Initiate Payment ─────────────────────────────────────────────────────

    public PaymentResponse initiatePayment(Long customerId, InitiatePaymentRequest request) {
        String txnId = generateTransactionId();

        PaymentTransaction txn = PaymentTransaction.builder()
                .transactionId(txnId)
                .orderId(request.getOrderId())
                .customerId(customerId)
                .amount(request.getAmount())
                .method(request.getMethod())
                .status(PaymentTransaction.PaymentStatus.INITIATED)
                .gatewayName(resolveGatewayName(request.getMethod()))
                .build();

        String checkoutUrl = null;

        if (request.getMethod() == PaymentTransaction.PaymentMethod.ONLINE) {
            // In production: call Razorpay/Stripe API here to get checkout URL
            // For now, simulate with a mock URL
            String mockGatewayRef = "GW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            txn.setGatewayTransactionRef(mockGatewayRef);
            checkoutUrl = "https://payment.delulufoods.com/checkout?ref=" + mockGatewayRef;
            log.info("Online payment initiated: txnId={}, gatewayRef={}", txnId, mockGatewayRef);
        } else if (request.getMethod() == PaymentTransaction.PaymentMethod.WALLET) {
            // Wallet deduction would call user-service here
            txn.setStatus(PaymentTransaction.PaymentStatus.SUCCESS);
            txn.setCompletedAt(LocalDateTime.now());
            txn.setGatewayName("WALLET");
            log.info("Wallet payment processed: txnId={}", txnId);
        } else if (request.getMethod() == PaymentTransaction.PaymentMethod.COD) {
            txn.setStatus(PaymentTransaction.PaymentStatus.PENDING);
            txn.setGatewayName("COD");
        }

        PaymentTransaction saved = paymentRepo.save(txn);
        PaymentResponse response = mapToResponse(saved);
        response.setCheckoutUrl(checkoutUrl);
        return response;
    }

    // ─── Handle Gateway Webhook ───────────────────────────────────────────────

    /**
     * Called by the payment gateway when payment status changes.
     * In production: verify webhook signature with gateway secret.
     */
    public PaymentResponse handleWebhook(WebhookRequest webhook) {
        PaymentTransaction txn = paymentRepo
                .findByTransactionId(webhook.getInternalTransactionId())
                .orElseThrow(() -> new PaymentException(
                    "Transaction not found: " + webhook.getInternalTransactionId(),
                    HttpStatus.NOT_FOUND));

        if ("SUCCESS".equalsIgnoreCase(webhook.getStatus())) {
            txn.setStatus(PaymentTransaction.PaymentStatus.SUCCESS);
            txn.setGatewayTransactionRef(webhook.getGatewayTransactionRef());
            txn.setCompletedAt(LocalDateTime.now());
            log.info("Payment SUCCESS: txnId={}", txn.getTransactionId());
        } else if ("FAILED".equalsIgnoreCase(webhook.getStatus())) {
            txn.setStatus(PaymentTransaction.PaymentStatus.FAILED);
            txn.setFailureReason(webhook.getFailureReason());
            log.warn("Payment FAILED: txnId={}, reason={}", txn.getTransactionId(), webhook.getFailureReason());
        }

        return mapToResponse(paymentRepo.save(txn));
    }

    // ─── Refund ───────────────────────────────────────────────────────────────

    public PaymentResponse refundPayment(Long orderId) {
        List<PaymentTransaction> transactions = paymentRepo.findByOrderIdOrderByCreatedAtDesc(orderId);

        PaymentTransaction successTxn = transactions.stream()
                .filter(t -> t.getStatus() == PaymentTransaction.PaymentStatus.SUCCESS)
                .findFirst()
                .orElseThrow(() -> new PaymentException(
                    "No successful payment found for this order.", HttpStatus.BAD_REQUEST));

        // In production: call gateway API to initiate refund
        successTxn.setStatus(PaymentTransaction.PaymentStatus.REFUNDED);
        successTxn.setCompletedAt(LocalDateTime.now());
        log.info("Refund processed for orderId={}, txnId={}", orderId, successTxn.getTransactionId());

        return mapToResponse(paymentRepo.save(successTxn));
    }

    // ─── Query ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<PaymentResponse> getOrderPayments(Long orderId) {
        return paymentRepo.findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(Long customerId) {
        return paymentRepo.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String generateTransactionId() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("PAY-%s-%05d", date, payCounter.incrementAndGet());
    }

    private String resolveGatewayName(PaymentTransaction.PaymentMethod method) {
        return switch (method) {
            case ONLINE -> "RAZORPAY";
            case WALLET -> "WALLET";
            case COD    -> "COD";
        };
    }

    private PaymentResponse mapToResponse(PaymentTransaction t) {
        return PaymentResponse.builder()
                .id(t.getId())
                .transactionId(t.getTransactionId())
                .orderId(t.getOrderId())
                .customerId(t.getCustomerId())
                .amount(t.getAmount())
                .method(t.getMethod())
                .status(t.getStatus())
                .gatewayTransactionRef(t.getGatewayTransactionRef())
                .gatewayName(t.getGatewayName())
                .failureReason(t.getFailureReason())
                .completedAt(t.getCompletedAt())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
