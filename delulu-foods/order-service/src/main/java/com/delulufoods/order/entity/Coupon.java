package com.delulufoods.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Platform-level discount coupons.
 * Admins create coupons; customers apply them at checkout.
 *
 * Coupon types:
 *   FLAT       - Fixed rupee discount (e.g., ₹50 off)
 *   PERCENTAGE - Percentage off the subtotal (e.g., 20% off up to ₹100)
 *   FREE_DELIVERY - Waives the delivery fee entirely
 */
@Entity
@Table(name = "coupons",
    indexes = {
        @Index(name = "idx_code", columnList = "code", unique = true),
        @Index(name = "idx_is_active", columnList = "isActive")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CouponType couponType;

    // For FLAT: the rupee amount off. For PERCENTAGE: the percentage value.
    @Column(nullable = false)
    private Double discountValue;

    // Max rupee discount cap for PERCENTAGE coupons (null = no cap)
    private Double maxDiscountAmount;

    // Minimum order value required to use this coupon
    @Column(nullable = false)
    @Builder.Default
    private Double minimumOrderValue = 0.0;

    // Total number of times this coupon can be used across all users
    private Integer totalUsageLimit;

    // Number of times a single user can use this coupon (usually 1)
    @Column(nullable = false)
    @Builder.Default
    private Integer perUserUsageLimit = 1;

    // How many times it has been used so far
    @Column(nullable = false)
    @Builder.Default
    private Integer usageCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;

    // If not null, coupon applies only to this restaurant
    private Long applicableRestaurantId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum CouponType {
        FLAT, PERCENTAGE, FREE_DELIVERY
    }

    public boolean isValid() {
        if (!isActive) return false;
        if (totalUsageLimit != null && usageCount >= totalUsageLimit) return false;
        LocalDateTime now = LocalDateTime.now();
        if (validFrom != null && now.isBefore(validFrom)) return false;
        if (validUntil != null && now.isAfter(validUntil)) return false;
        return true;
    }

    /**
     * Calculates the actual discount amount for a given order subtotal.
     */
    public Double calculateDiscount(Double subtotal, Double deliveryFee) {
        return switch (couponType) {
            case FLAT -> Math.min(discountValue, subtotal);
            case PERCENTAGE -> {
                double discount = subtotal * (discountValue / 100.0);
                yield maxDiscountAmount != null ? Math.min(discount, maxDiscountAmount) : discount;
            }
            case FREE_DELIVERY -> deliveryFee != null ? deliveryFee : 0.0;
        };
    }
}
