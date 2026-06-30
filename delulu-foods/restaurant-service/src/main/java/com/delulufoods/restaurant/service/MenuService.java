package com.delulufoods.restaurant.service;

import com.delulufoods.restaurant.dto.request.MenuCategoryRequest;
import com.delulufoods.restaurant.dto.request.MenuItemRequest;
import com.delulufoods.restaurant.dto.response.MenuCategoryResponse;
import com.delulufoods.restaurant.dto.response.MenuItemResponse;
import com.delulufoods.restaurant.entity.MenuCategory;
import com.delulufoods.restaurant.entity.MenuItem;
import com.delulufoods.restaurant.entity.Restaurant;
import com.delulufoods.restaurant.exception.RestaurantException;
import com.delulufoods.restaurant.repository.MenuCategoryRepository;
import com.delulufoods.restaurant.repository.MenuItemRepository;
import com.delulufoods.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuService {

    private final RestaurantRepository restaurantRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;

    // ─── Category operations ──────────────────────────────────────────────────

    public MenuCategoryResponse addCategory(Long ownerId, Long restaurantId, MenuCategoryRequest request) {
        Restaurant restaurant = getOwnedRestaurant(ownerId, restaurantId);

        MenuCategory category = MenuCategory.builder()
                .restaurant(restaurant)
                .name(request.getName().trim())
                .description(request.getDescription())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .isActive(true)
                .build();

        return mapCategoryToResponse(menuCategoryRepository.save(category));
    }

    public MenuCategoryResponse updateCategory(Long ownerId, Long restaurantId,
                                               Long categoryId, MenuCategoryRequest request) {
        Restaurant restaurant = getOwnedRestaurant(ownerId, restaurantId);
        MenuCategory category = menuCategoryRepository.findByIdAndRestaurant(categoryId, restaurant)
                .orElseThrow(() -> new RestaurantException("Category not found.", HttpStatus.NOT_FOUND));

        category.setName(request.getName().trim());
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getDisplayOrder() != null) category.setDisplayOrder(request.getDisplayOrder());
        if (request.getIsActive() != null) category.setIsActive(request.getIsActive());

        return mapCategoryToResponse(menuCategoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<MenuCategoryResponse> getCategories(Long restaurantId) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        return menuCategoryRepository
                .findByRestaurantAndIsActiveOrderByDisplayOrderAsc(restaurant, true)
                .stream().map(this::mapCategoryToResponse).collect(Collectors.toList());
    }

    // ─── Menu Item operations ─────────────────────────────────────────────────

    public MenuItemResponse addMenuItem(Long ownerId, Long restaurantId,
                                        Long categoryId, MenuItemRequest request) {
        Restaurant restaurant = getOwnedRestaurant(ownerId, restaurantId);
        MenuCategory category = menuCategoryRepository.findByIdAndRestaurant(categoryId, restaurant)
                .orElseThrow(() -> new RestaurantException("Category not found.", HttpStatus.NOT_FOUND));

        MenuItem item = MenuItem.builder()
                .category(category)
                .name(request.getName().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .discountedPrice(request.getDiscountedPrice())
                .imageUrl(request.getImageUrl())
                .foodType(request.getFoodType() != null ? request.getFoodType() : MenuItem.FoodType.VEG)
                .isAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .isBestseller(request.getIsBestseller() != null ? request.getIsBestseller() : false)
                .caloriesKcal(request.getCaloriesKcal())
                .prepTimeMinutes(request.getPrepTimeMinutes() != null ? request.getPrepTimeMinutes() : 15)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();

        return mapItemToResponse(menuItemRepository.save(item));
    }

    public MenuItemResponse updateMenuItem(Long ownerId, Long restaurantId,
                                           Long itemId, MenuItemRequest request) {
        getOwnedRestaurant(ownerId, restaurantId);
        MenuItem item = menuItemRepository.findByIdAndCategoryRestaurantId(itemId, restaurantId)
                .orElseThrow(() -> new RestaurantException("Menu item not found.", HttpStatus.NOT_FOUND));

        item.setName(request.getName().trim());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setDiscountedPrice(request.getDiscountedPrice());
        if (request.getImageUrl() != null) item.setImageUrl(request.getImageUrl());
        if (request.getFoodType() != null) item.setFoodType(request.getFoodType());
        if (request.getIsAvailable() != null) item.setIsAvailable(request.getIsAvailable());
        if (request.getIsBestseller() != null) item.setIsBestseller(request.getIsBestseller());
        if (request.getCaloriesKcal() != null) item.setCaloriesKcal(request.getCaloriesKcal());
        if (request.getPrepTimeMinutes() != null) item.setPrepTimeMinutes(request.getPrepTimeMinutes());
        if (request.getDisplayOrder() != null) item.setDisplayOrder(request.getDisplayOrder());

        return mapItemToResponse(menuItemRepository.save(item));
    }

    public void toggleItemAvailability(Long ownerId, Long restaurantId, Long itemId) {
        getOwnedRestaurant(ownerId, restaurantId);
        MenuItem item = menuItemRepository.findByIdAndCategoryRestaurantId(itemId, restaurantId)
                .orElseThrow(() -> new RestaurantException("Menu item not found.", HttpStatus.NOT_FOUND));
        item.setIsAvailable(!item.getIsAvailable());
        menuItemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getBestsellers(Long restaurantId) {
        return menuItemRepository.findBestsellersByRestaurant(restaurantId)
                .stream().map(this::mapItemToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> searchItems(Long restaurantId, String query) {
        return menuItemRepository.searchItemsInRestaurant(restaurantId, query)
                .stream().map(this::mapItemToResponse).collect(Collectors.toList());
    }

    // ─── Private Helpers ─────────────────────────────────────────────────────

    private Restaurant getOwnedRestaurant(Long ownerId, Long restaurantId) {
        return restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId)
                .orElseThrow(() -> new RestaurantException(
                        "Restaurant not found or permission denied.", HttpStatus.FORBIDDEN));
    }

    private Restaurant getRestaurantById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantException("Restaurant not found.", HttpStatus.NOT_FOUND));
    }

    private MenuCategoryResponse mapCategoryToResponse(MenuCategory c) {
        return MenuCategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .displayOrder(c.getDisplayOrder())
                .isActive(c.getIsActive())
                .items(c.getItems().stream().map(this::mapItemToResponse).collect(Collectors.toList()))
                .build();
    }

    private MenuItemResponse mapItemToResponse(MenuItem i) {
        return MenuItemResponse.builder()
                .id(i.getId())
                .categoryId(i.getCategory().getId())
                .name(i.getName())
                .description(i.getDescription())
                .price(i.getPrice())
                .discountedPrice(i.getDiscountedPrice())
                .effectivePrice(i.getEffectivePrice())
                .imageUrl(i.getImageUrl())
                .foodType(i.getFoodType())
                .isAvailable(i.getIsAvailable())
                .isBestseller(i.getIsBestseller())
                .caloriesKcal(i.getCaloriesKcal())
                .prepTimeMinutes(i.getPrepTimeMinutes())
                .rating(i.getRating())
                .totalRatings(i.getTotalRatings())
                .displayOrder(i.getDisplayOrder())
                .build();
    }
}
