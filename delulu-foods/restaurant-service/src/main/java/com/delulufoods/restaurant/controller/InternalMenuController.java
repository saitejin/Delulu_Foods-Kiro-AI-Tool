package com.delulufoods.restaurant.controller;

import com.delulufoods.restaurant.dto.response.MenuItemResponse;
import com.delulufoods.restaurant.entity.MenuItem;
import com.delulufoods.restaurant.exception.RestaurantException;
import com.delulufoods.restaurant.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Internal controller consumed ONLY by other microservices (order-service via Feign).
 * Not exposed to end users — the API gateway does NOT route /api/v1/menus/internal.
 *
 * This avoids circular dependencies: order-service needs item details,
 * but we don't want to couple it tightly to restaurant-service's full API.
 */
@RestController
@RequestMapping("/api/v1/menus/internal")
@RequiredArgsConstructor
public class InternalMenuController {

    private final MenuItemRepository menuItemRepository;

    /**
     * Returns a lightweight menu item DTO for use by order-service.
     * Called by RestaurantClient Feign interface in order-service.
     */
    @GetMapping("/items/{itemId}")
    public MenuItemResponse getItemById(@PathVariable Long itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new RestaurantException(
                        "Menu item not found: " + itemId, HttpStatus.NOT_FOUND));

        return MenuItemResponse.builder()
                .id(item.getId())
                .categoryId(item.getCategory().getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .discountedPrice(item.getDiscountedPrice())
                .effectivePrice(item.getEffectivePrice())
                .imageUrl(item.getImageUrl())
                .foodType(item.getFoodType())
                .isAvailable(item.getIsAvailable())
                .isBestseller(item.getIsBestseller())
                .caloriesKcal(item.getCaloriesKcal())
                .prepTimeMinutes(item.getPrepTimeMinutes())
                .rating(item.getRating())
                .totalRatings(item.getTotalRatings())
                .displayOrder(item.getDisplayOrder())
                .build();
    }
}
