package com.delulufoods.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Tracks coupon usage per order for audit and abuse prevention.
 */
@Entity
@Table(name = "applied_coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppliedCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false, length = 30)
    private String couponCode;

    @Column(nullable = false)
    private Double discountAmount;

    @Column(nullable = false)
    private Long customerId;

    @CreationTimestamp
    private LocalDateTime appliedAt;
}
