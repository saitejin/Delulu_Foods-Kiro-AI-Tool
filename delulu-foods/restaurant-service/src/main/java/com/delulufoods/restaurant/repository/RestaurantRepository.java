package com.delulufoods.restaurant.repository;

import com.delulufoods.restaurant.entity.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    // Find all restaurants owned by a chef
    List<Restaurant> findByOwnerId(Long ownerId);

    // Browse active restaurants in a city (with pagination)
    Page<Restaurant> findByCityIgnoreCaseAndStatus(
            String city,
            Restaurant.RestaurantStatus status,
            Pageable pageable
    );

    // Search by name or cuisine type
    @Query("""
        SELECT r FROM Restaurant r
        WHERE r.status = 'ACTIVE'
        AND r.city = :city
        AND (
            LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :query, '%'))
        )
    """)
    Page<Restaurant> searchRestaurants(
            @Param("city") String city,
            @Param("query") String query,
            Pageable pageable
    );

    // Veg-only filter
    Page<Restaurant> findByCityIgnoreCaseAndStatusAndIsVegOnly(
            String city,
            Restaurant.RestaurantStatus status,
            Boolean isVegOnly,
            Pageable pageable
    );

    Optional<Restaurant> findByIdAndOwnerId(Long id, Long ownerId);

    // Get restaurant with all menu data eagerly loaded
    @Query("""
        SELECT DISTINCT r FROM Restaurant r
        LEFT JOIN FETCH r.menuCategories mc
        LEFT JOIN FETCH mc.items
        WHERE r.id = :id
    """)
    Optional<Restaurant> findByIdWithMenu(@Param("id") Long id);

    // Top-rated restaurants in a city
    @Query("""
        SELECT r FROM Restaurant r
        WHERE r.status = 'ACTIVE'
        AND r.city = :city
        ORDER BY r.rating DESC
    """)
    Page<Restaurant> findTopRatedInCity(@Param("city") String city, Pageable pageable);
}
