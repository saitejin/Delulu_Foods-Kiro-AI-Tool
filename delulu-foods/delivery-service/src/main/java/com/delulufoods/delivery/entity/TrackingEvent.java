package com.delulufoods.delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Individual status event in the delivery timeline.
 * Powers the real-time order tracking screen visible to customers.
 */
@Entity
@Table(name = "tracking_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_id", nullable = false)
    private DeliveryTracking tracking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private DeliveryTracking.TrackingStatus status;

    @Column(nullable = false, length = 300)
    private String description;   // e.g., "Rahul has picked up your order"

    @CreationTimestamp
    private LocalDateTime occurredAt;
}
