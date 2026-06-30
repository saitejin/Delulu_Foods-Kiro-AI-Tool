package com.delulufoods.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
/**
 * Represents a restaurant on the Delulu Foods platform.
 * Each restaurant is owned by a CHEF account (linked via ownerId from auth-service).
 */
@Entity
@Table(name = "restaurants",
    indexes = {
        @Index(name = "idx_owner_id", columnList = "ownerId"),
        @Index(name = "idx_city", columnList = "city"),
        @Index(name = "idx_status", columnList = "status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to auth-service account (restaurant owner/chef)
    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 100)
    private String cuisineType;   // e.g., "North Indian, Chinese"

    @Column(nullable = false, length = 300)
    private String addressLine;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 10)
    private String pincode;

    private Double latitude;
    private Double longitude;

    @Column(length = 15)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 512)
    private String logoUrl;

    @Column(length = 512)
    private String coverImageUrl;

    // Average delivery time in minutes
    @Column(nullable = false)
    @Builder.Default
    private Integer avgDeliveryTimeMinutes = 30;

    // Minimum order value to place an order
    @Column(nullable = false)
    @Builder.Default
    private Double minimumOrderValue = 99.0;

    // Platform delivery fee charged to the customer
    @Column(nullable = false)
    @Builder.Default
    private Double deliveryFee = 30.0;

    @Column(nullable = false)
    @Builder.Default
    private Double rating = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalRatings = 0;

    // Operating hours
    private LocalTime opensAt;
    private LocalTime closesAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RestaurantStatus status = RestaurantStatus.PENDING_APPROVAL;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isVegOnly = false;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<MenuCategory> menuCategories = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum RestaurantStatus {
        PENDING_APPROVAL,   // Submitted by chef, not yet approved
        ACTIVE,             // Live on platform
        TEMPORARILY_CLOSED, // Restaurant closed for the day
        SUSPENDED,          // Suspended due to policy violation
        PERMANENTLY_CLOSED  // No longer operational
    }

    public boolean isOpen() {
        if (status != RestaurantStatus.ACTIVE) return false;
        if (opensAt == null || closesAt == null) return true;
        LocalTime now = LocalTime.now();
        return now.isAfter(opensAt) && now.isBefore(closesAt);
    }
}
