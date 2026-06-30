package com.delulufoods.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A customer's active cart. One cart per customer at a time.
 * A cart is tied to a single restaurant — mixing restaurants is not allowed.
 */
@Entity
@Table(name = "carts",
    indexes = {
        @Index(name = "idx_customer_id", columnList = "customerId", unique = true)
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long customerId;

    @Column(nullable = false)
    private Long restaurantId;

    @Column(nullable = false, length = 150)
    private String restaurantName;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * Calculates the cart subtotal (sum of all item totals).
     */
    public Double getSubtotal() {
        return items.stream()
                .mapToDouble(item -> item.getEffectivePrice() * item.getQuantity())
                .sum();
    }

    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }
}
