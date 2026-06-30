package com.delulufoods.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Persists in-app notifications for each user.
 * Users can view their notification inbox from the app.
 */
@Entity
@Table(name = "notifications",
    indexes = {
        @Index(name = "idx_recipient_id", columnList = "recipientId"),
        @Index(name = "idx_is_read", columnList = "isRead"),
        @Index(name = "idx_type", columnList = "type")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The user (customer, chef, rider, admin) who should see this notification
    @Column(nullable = false)
    private Long recipientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    // Optional reference to the related entity (order ID, payment ID, etc.)
    private Long referenceId;

    @Column(length = 50)
    private String referenceType;   // "ORDER", "PAYMENT", "RESTAURANT"

    @Column(nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime readAt;

    public enum NotificationType {
        ORDER_PLACED,
        ORDER_CONFIRMED,
        ORDER_PREPARING,
        ORDER_READY,
        ORDER_OUT_FOR_DELIVERY,
        ORDER_DELIVERED,
        ORDER_CANCELLED,
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        REFUND_PROCESSED,
        RESTAURANT_APPROVED,
        NEW_ORDER_FOR_RESTAURANT,   // Sent to CHEF
        RIDER_ASSIGNED,
        PROMOTIONAL,
        SYSTEM
    }
}
