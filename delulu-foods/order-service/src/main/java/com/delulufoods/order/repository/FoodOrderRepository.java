package com.delulufoods.order.repository;

import com.delulufoods.order.entity.FoodOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    // Customer order history
    Page<FoodOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);

    // Restaurant order dashboard
    Page<FoodOrder> findByRestaurantIdAndStatusOrderByCreatedAtDesc(
            Long restaurantId, FoodOrder.OrderStatus status, Pageable pageable);

    Page<FoodOrder> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId, Pageable pageable);

    Optional<FoodOrder> findByOrderNumber(String orderNumber);

    Optional<FoodOrder> findByIdAndCustomerId(Long id, Long customerId);

    // Active orders for a delivery agent
    List<FoodOrder> findByDeliveryAgentIdAndStatusIn(
            Long agentId, List<FoodOrder.OrderStatus> statuses);

    // Revenue report query for restaurant
    @Query("""
        SELECT SUM(o.finalAmount) FROM FoodOrder o
        WHERE o.restaurantId = :restaurantId
        AND o.status = 'DELIVERED'
        AND o.createdAt BETWEEN :from AND :to
    """)
    Double calculateRevenue(
            @Param("restaurantId") Long restaurantId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // Check if customer has ever ordered from a restaurant (for review eligibility)
    boolean existsByCustomerIdAndRestaurantIdAndStatus(
            Long customerId, Long restaurantId, FoodOrder.OrderStatus status);
}
