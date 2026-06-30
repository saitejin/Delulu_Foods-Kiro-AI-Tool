package com.delulufoods.order.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * A single line item in a customer's cart.
 * Stores a snapshot of item price at the time it was added.
 */
@Entity
@Table(name = "cart_items",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_cart_menu_item", columnNames = {"cart_id", "menuItemId"})
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @Column(nullable = false)
    private Long menuItemId;

    @Column(nullable = false, length = 150)
    private String itemName;

    // Original price snapshot (price at time of adding to cart)
    @Column(nullable = false)
    private Double originalPrice;

    // Effective price (after discount, if any)
    @Column(nullable = false)
    private Double effectivePrice;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    @Column(length = 512)
    private String imageUrl;

    // VEG / NON_VEG / EGG / VEGAN
    @Column(length = 15)
    private String foodType;

    public Double getItemTotal() {
        return effectivePrice * quantity;
    }
}
