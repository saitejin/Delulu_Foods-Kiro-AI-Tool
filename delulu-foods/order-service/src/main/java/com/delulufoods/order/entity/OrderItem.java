package com.delulufoods.order.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * A snapshot of a menu item at the time the order was placed.
 * Prices are locked in — if the restaurant changes prices later,
 * historical orders remain accurate.
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private FoodOrder order;

    @Column(nullable = false)
    private Long menuItemId;

    @Column(nullable = false, length = 150)
    private String itemName;

    @Column(nullable = false)
    private Double priceAtOrderTime;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double itemTotal;   // priceAtOrderTime * quantity

    @Column(length = 512)
    private String imageUrl;

    @Column(length = 15)
    private String foodType;
}
