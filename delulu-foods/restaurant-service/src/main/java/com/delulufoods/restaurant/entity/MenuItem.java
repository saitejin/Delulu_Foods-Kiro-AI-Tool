package com.delulufoods.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a single dish or item available in a restaurant's menu.
 * Each item belongs to a MenuCategory.
 */
@Entity
@Table(name = "menu_items",
    indexes = {
        @Index(name = "idx_category_id", columnList = "category_id"),
        @Index(name = "idx_is_available", columnList = "isAvailable")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private MenuCategory category;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private Double price;

    // Discounted price (null means no discount active)
    private Double discountedPrice;

    @Column(length = 512)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private FoodType foodType = FoodType.VEG;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isAvailable = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isBestseller = false;

    // Calories info (optional but good for health-conscious users)
    private Integer caloriesKcal;

    // Preparation time estimate in minutes
    @Column(nullable = false)
    @Builder.Default
    private Integer prepTimeMinutes = 15;

    @Column(nullable = false)
    @Builder.Default
    private Double rating = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalRatings = 0;

    // Display order within category
    @Column(nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum FoodType {
        VEG,        // Pure vegetarian
        NON_VEG,    // Contains meat/poultry/seafood
        EGG,        // Eggetarian
        VEGAN       // No animal products at all
    }

    /**
     * Returns the effective price (discounted if available, else original).
     */
    public Double getEffectivePrice() {
        return (discountedPrice != null && discountedPrice > 0) ? discountedPrice : price;
    }
}
