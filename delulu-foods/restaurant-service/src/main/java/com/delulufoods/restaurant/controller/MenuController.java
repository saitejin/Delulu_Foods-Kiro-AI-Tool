package com.delulufoods.restaurant.controller;

import com.delulufoods.restaurant.dto.request.MenuCategoryRequest;
import com.delulufoods.restaurant.dto.request.MenuItemRequest;
import com.delulufoods.restaurant.dto.response.ApiResponse;
import com.delulufoods.restaurant.dto.response.MenuCategoryResponse;
import com.delulufoods.restaurant.dto.response.MenuItemResponse;
import com.delulufoods.restaurant.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Menu (Category + Items) management.
 *
 * Base URL: /api/v1/menus
 *
 * PUBLIC:
 *   GET  /public/{restaurantId}/categories        - Get menu categories
 *   GET  /public/{restaurantId}/bestsellers       - Get bestsellers
 *   GET  /public/{restaurantId}/search            - Search items
 *
 * CHEF:
 *   POST   /{restaurantId}/categories             - Add category
 *   PUT    /{restaurantId}/categories/{id}        - Update category
 *   POST   /{restaurantId}/categories/{id}/items  - Add item to category
 *   PUT    /{restaurantId}/items/{itemId}         - Update item
 *   PUT    /{restaurantId}/items/{itemId}/toggle  - Toggle availability
 */
@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    // ─── Public ───────────────────────────────────────────────────────────────

    @GetMapping("/public/{restaurantId}/categories")
    public ResponseEntity<ApiResponse<List<MenuCategoryResponse>>> getCategories(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success("Menu categories fetched.",
                menuService.getCategories(restaurantId)));
    }

    @GetMapping("/public/{restaurantId}/bestsellers")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getBestsellers(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success("Bestsellers fetched.",
                menuService.getBestsellers(restaurantId)));
    }

    @GetMapping("/public/{restaurantId}/search")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> searchItems(
            @PathVariable Long restaurantId,
            @RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success("Search results.",
                menuService.searchItems(restaurantId, query)));
    }

    // ─── Chef: Category Management ────────────────────────────────────────────

    @PostMapping("/{restaurantId}/categories")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> addCategory(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuCategoryRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category added.",
                        menuService.addCategory(ownerId, restaurantId, request)));
    }

    @PutMapping("/{restaurantId}/categories/{categoryId}")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> updateCategory(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId,
            @PathVariable Long categoryId,
            @Valid @RequestBody MenuCategoryRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Category updated.",
                menuService.updateCategory(ownerId, restaurantId, categoryId, request)));
    }

    // ─── Chef: Item Management ────────────────────────────────────────────────

    @PostMapping("/{restaurantId}/categories/{categoryId}/items")
    public ResponseEntity<ApiResponse<MenuItemResponse>> addItem(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId,
            @PathVariable Long categoryId,
            @Valid @RequestBody MenuItemRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Menu item added.",
                        menuService.addMenuItem(ownerId, restaurantId, categoryId, request)));
    }

    @PutMapping("/{restaurantId}/items/{itemId}")
    public ResponseEntity<ApiResponse<MenuItemResponse>> updateItem(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId,
            @PathVariable Long itemId,
            @Valid @RequestBody MenuItemRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Item updated.",
                menuService.updateMenuItem(ownerId, restaurantId, itemId, request)));
    }

    @PutMapping("/{restaurantId}/items/{itemId}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleAvailability(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId,
            @PathVariable Long itemId) {

        menuService.toggleItemAvailability(ownerId, restaurantId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item availability toggled."));
    }
}
