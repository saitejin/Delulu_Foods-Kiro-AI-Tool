package com.delulufoods.delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a delivery rider on the Delulu Foods platform.
 * Links to the auth-service account (accountId where role = RIDER).
 */
@Entity
@Table(name = "delivery_agents",
    indexes = {
        @Index(name = "idx_account_id", columnList = "accountId", unique = true),
        @Index(name = "idx_status", columnList = "status")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryAgent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long accountId;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(length = 512)
    private String profilePictureUrl;

    @Column(length = 20)
    private String vehicleNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private VehicleType vehicleType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AgentStatus status = AgentStatus.OFFLINE;

    // Real-time location (updated by rider's app)
    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime locationUpdatedAt;

    @Column(nullable = false)
    @Builder.Default
    private Double rating = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalDeliveries = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum AgentStatus {
        ONLINE,      // Available for assignments
        ON_DELIVERY, // Currently delivering
        OFFLINE      // Not available
    }

    public enum VehicleType {
        BICYCLE, MOTORCYCLE, CAR
    }
}
