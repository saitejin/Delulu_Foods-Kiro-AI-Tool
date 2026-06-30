package com.delulufoods.restaurant.repository;

import com.delulufoods.restaurant.entity.MenuItem;
import com.delulufoods.restaurant.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByCategoryAndIsAvailableOrderByDisplayOrderAsc(
            MenuCategory category, Boolean isAvailable);

    List<MenuItem> findByCategoryOrderByDisplayOrderAsc(MenuCategory category);

    // Get all available bestsellers for a restaurant
    @Query("""
        SELECT mi FROM MenuItem mi
        JOIN mi.category mc
        WHERE mc.restaurant.id = :restaurantId
        AND mi.isBestseller = true
        AND mi.isAvailable = true
    """)
    List<MenuItem> findBestsellersByRestaurant(@Param("restaurantId") Long restaurantId);

    // Search items within a restaurant
    @Query("""
        SELECT mi FROM MenuItem mi
        JOIN mi.category mc
        WHERE mc.restaurant.id = :restaurantId
        AND LOWER(mi.name) LIKE LOWER(CONCAT('%', :query, '%'))
        AND mi.isAvailable = true
    """)
    List<MenuItem> searchItemsInRestaurant(
            @Param("restaurantId") Long restaurantId,
            @Param("query") String query
    );

    Optional<MenuItem> findByIdAndCategoryRestaurantId(Long id, Long restaurantId);
}
