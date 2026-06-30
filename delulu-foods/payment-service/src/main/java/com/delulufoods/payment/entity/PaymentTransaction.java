package com.delulufoods.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Records every payment attempt for an order.
 * Multiple attempts can exist per order (e.g., failed then successful).
 */
@Entity
@Table(name = "payment_transactions",
    indexes = {
        @Index(name = "idx_order_id", columnList = "orderId"),
        @Index(name = "idx_customer_id", columnList = "customerId"),
        @Index(name = "idx_txn_ref", columnList = "gatewayTransactionRef", unique = true)
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String transactionId;        // Our internal ID: PAY-YYYYMMDD-NNNNN

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.INITIATED;

    @Column(length = 200)
    private String gatewayTransactionRef;   // ID returned by payment gateway (Razorpay etc.)

    @Column(length = 500)
    private String failureReason;

    @Column(length = 50)
    private String gatewayName;             // e.g., "RAZORPAY", "WALLET", "COD"

    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum PaymentMethod {
        ONLINE, WALLET, COD
    }

    public enum PaymentStatus {
        INITIATED,
        SUCCESS,
        FAILED,
        REFUNDED,
        PENDING
    }
}
