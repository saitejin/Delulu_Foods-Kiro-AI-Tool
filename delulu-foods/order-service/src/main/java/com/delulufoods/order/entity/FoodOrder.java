package com.delulufoods.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a placed food order.
 * Named FoodOrder to avoid clash with SQL reserved word "ORDER".
 *
 * Order lifecycle:
 *   PENDING → CONFIRMED → PREPARING → READY_FOR_PICKUP
 *   → OUT_FOR_DELIVERY → DELIVERED → (optionally) CANCELLED
 */
@Entity
@Table(name = "food_orders",
    indexes = {
        @Index(name = "idx_customer_id", columnList = "customerId"),
        @Index(name = "idx_restaurant_id", columnList = "restaurantId"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_order_number", columnList = "orderNumber", unique = true)
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FoodOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Human-readable unique order identifier (e.g., DLF-20240601-00042)
    @Column(nullable = false, unique = true, length = 30)
    private String orderNumber;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long restaurantId;

    @Column(nullable = false, length = 150)
    private String restaurantName;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    // ─── Delivery Address Snapshot ────────────────────────────────────────────
    // We snapshot the address because users can change addresses later
    @Column(nullable = false, length = 300)
    private String deliveryAddressLine;

    @Column(nullable = false, length = 100)
    private String deliveryCity;

    @Column(nullable = false, length = 10)
    private String deliveryPincode;

    private Double deliveryLatitude;
    private Double deliveryLongitude;

    // ─── Pricing ──────────────────────────────────────────────────────────────
    @Column(nullable = false)
    private Double itemsTotal;          // Sum of all item totals

    @Column(nullable = false)
    @Builder.Default
    private Double deliveryFee = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Double platformFee = 5.0;   // Delulu's platform fee

    @Column(nullable = false)
    @Builder.Default
    private Double taxAmount = 0.0;     // 5% GST on food

    @Column(nullable = false)
    @Builder.Default
    private Double discountAmount = 0.0;

    @Column(nullable = false)
    private Double finalAmount;         // What the customer actually pays

    // ─── Status & Payment ─────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(length = 100)
    private String paymentTransactionId;

    // ─── Delivery ─────────────────────────────────────────────────────────────
    private Long deliveryAgentId;

    @Column(length = 100)
    private String deliveryAgentName;

    private LocalDateTime estimatedDeliveryAt;
    private LocalDateTime actualDeliveryAt;

    // Customer instructions to restaurant
    @Column(length = 500)
    private String cookingInstructions;

    // Cancellation
    @Column(length = 300)
    private String cancellationReason;
    private LocalDateTime cancelledAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isRated = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ─── Enums ────────────────────────────────────────────────────────────────

    public enum OrderStatus {
        PENDING,            // Just placed, waiting for payment confirmation
        CONFIRMED,          // Payment done, restaurant notified
        PREPARING,          // Restaurant is cooking
        READY_FOR_PICKUP,   // Food ready, waiting for delivery agent
        OUT_FOR_DELIVERY,   // Rider picked up the order
        DELIVERED,          // Customer received the order
        CANCELLED           // Order was cancelled
    }

    public enum PaymentMethod {
        ONLINE,     // UPI / Net Banking / Card
        WALLET,     // Delulu wallet balance
        COD         // Cash on delivery
    }

    public enum PaymentStatus {
        PENDING,
        PAID,
        FAILED,
        REFUNDED
    }
}
