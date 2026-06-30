package com.delulufoods.restaurant.repository;

import com.delulufoods.restaurant.entity.Restaurant;
import com.delulufoods.restaurant.entity.RestaurantReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantReviewRepository extends JpaRepository<RestaurantReview, Long> {

    Page<RestaurantReview> findByRestaurantAndIsVisibleOrderByCreatedAtDesc(
            Restaurant restaurant, Boolean isVisible, Pageable pageable);

    boolean existsByCustomerIdAndRestaurantIdAndOrderId(
            Long customerId, Long restaurantId, Long orderId);

    @Query("SELECT AVG(r.rating) FROM RestaurantReview r WHERE r.restaurant = :restaurant AND r.isVisible = true")
    Double calculateAverageRating(@Param("restaurant") Restaurant restaurant);

    @Query("SELECT COUNT(r) FROM RestaurantReview r WHERE r.restaurant = :restaurant AND r.isVisible = true")
    Long countVisibleReviews(@Param("restaurant") Restaurant restaurant);
}
