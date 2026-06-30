package com.delulufoods.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Customer review for a restaurant after completing an order.
 * Rating updates the restaurant's average rating automatically.
 */
@Entity
@Table(name = "restaurant_reviews",
    indexes = {
        @Index(name = "idx_restaurant_id", columnList = "restaurant_id"),
        @Index(name = "idx_customer_id", columnList = "customerId")
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_customer_restaurant_order",
            columnNames = {"customerId", "restaurant_id", "orderId"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long orderId;

    // Rating between 1 and 5
    @Column(nullable = false)
    private Integer rating;

    @Column(length = 1000)
    private String reviewText;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isVisible = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
