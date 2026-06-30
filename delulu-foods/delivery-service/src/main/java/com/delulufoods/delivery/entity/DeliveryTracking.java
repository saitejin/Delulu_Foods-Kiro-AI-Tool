package com.delulufoods.delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tracks the real-time delivery status of an order.
 * One DeliveryTracking record per order.
 */
@Entity
@Table(name = "delivery_tracking",
    indexes = {
        @Index(name = "idx_order_id", columnList = "orderId", unique = true),
        @Index(name = "idx_agent_id", columnList = "agentId")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false, length = 30)
    private String orderNumber;

    private Long agentId;
    private String agentName;
    private String agentPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private TrackingStatus trackingStatus = TrackingStatus.ORDER_PLACED;

    // Current rider location
    private Double riderLatitude;
    private Double riderLongitude;
    private LocalDateTime locationUpdatedAt;

    // Destination
    private Double destinationLatitude;
    private Double destinationLongitude;
    private String destinationAddress;

    private LocalDateTime estimatedArrival;
    private LocalDateTime actualDeliveredAt;

    @OneToMany(mappedBy = "tracking", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TrackingEvent> events = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum TrackingStatus {
        ORDER_PLACED,
        ORDER_CONFIRMED,
        PREPARING,
        READY_FOR_PICKUP,
        RIDER_ASSIGNED,
        RIDER_HEADING_TO_RESTAURANT,
        ORDER_PICKED_UP,
        OUT_FOR_DELIVERY,
        ARRIVING_SOON,
        DELIVERED
    }
}
