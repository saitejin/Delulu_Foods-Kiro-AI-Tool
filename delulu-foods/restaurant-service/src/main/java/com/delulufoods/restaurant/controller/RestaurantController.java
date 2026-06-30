package com.delulufoods.restaurant.controller;

import com.delulufoods.restaurant.dto.request.RestaurantRequest;
import com.delulufoods.restaurant.dto.response.ApiResponse;
import com.delulufoods.restaurant.dto.response.RestaurantResponse;
import com.delulufoods.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Restaurant operations.
 *
 * Base URL: /api/v1/restaurants
 *
 * PUBLIC (no auth):
 *   GET  /browse              - Browse restaurants by city
 *   GET  /search              - Search restaurants
 *   GET  /top-rated           - Top rated restaurants in a city
 *   GET  /{id}                - Get restaurant details + menu
 *
 * CHEF (role = CHEF):
 *   POST   /                  - Register new restaurant
 *   PUT    /{id}              - Update restaurant details
 *   PUT    /{id}/toggle-status - Open/close restaurant
 *   GET    /my-restaurants    - Get own restaurants
 *
 * ADMIN:
 *   PUT  /{id}/approve        - Approve restaurant
 */
@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    // ─── Public Endpoints ─────────────────────────────────────────────────────

    @GetMapping("/browse")
    public ResponseEntity<ApiResponse<Page<RestaurantResponse>>> browse(
            @RequestParam String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<RestaurantResponse> restaurants = restaurantService.browseRestaurants(
                city, PageRequest.of(page, size, Sort.by("rating").descending()));
        return ResponseEntity.ok(ApiResponse.success("Restaurants fetched.", restaurants));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<RestaurantResponse>>> search(
            @RequestParam String city,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<RestaurantResponse> results = restaurantService.searchRestaurants(
                city, query, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Search results.", results));
    }

    @GetMapping("/top-rated")
    public ResponseEntity<ApiResponse<Page<RestaurantResponse>>> topRated(
            @RequestParam String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.success("Top rated restaurants.",
                restaurantService.getTopRated(city, PageRequest.of(page, size))));
    }

    @GetMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getRestaurant(
            @PathVariable Long restaurantId) {

        RestaurantResponse response = restaurantService.getRestaurantWithMenu(restaurantId);
        return ResponseEntity.ok(ApiResponse.success("Restaurant details fetched.", response));
    }

    // ─── Chef Endpoints ───────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse<RestaurantResponse>> registerRestaurant(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @RequestHeader("X-Delulu-User-Role") String role,
            @Valid @RequestBody RestaurantRequest request) {

        if (!"CHEF".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only chefs can register restaurants.", 403));
        }
        RestaurantResponse restaurant = restaurantService.registerRestaurant(ownerId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Restaurant registered! Pending admin approval.", restaurant));
    }

    @PutMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateRestaurant(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId,
            @Valid @RequestBody RestaurantRequest request) {

        return ResponseEntity.ok(ApiResponse.success("Restaurant updated.",
                restaurantService.updateRestaurant(ownerId, restaurantId, request)));
    }

    @PutMapping("/{restaurantId}/toggle-status")
    public ResponseEntity<ApiResponse<RestaurantResponse>> toggleStatus(
            @RequestHeader("X-Delulu-User-Id") Long ownerId,
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(ApiResponse.success("Restaurant status updated.",
                restaurantService.toggleStatus(ownerId, restaurantId)));
    }

    @GetMapping("/my-restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getMyRestaurants(
            @RequestHeader("X-Delulu-User-Id") Long ownerId) {

        return ResponseEntity.ok(ApiResponse.success("Your restaurants.",
                restaurantService.getMyRestaurants(ownerId)));
    }

    // ─── Admin Endpoints ──────────────────────────────────────────────────────

    @PutMapping("/{restaurantId}/approve")
    public ResponseEntity<ApiResponse<RestaurantResponse>> approve(
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long restaurantId) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can approve restaurants.", 403));
        }
        return ResponseEntity.ok(ApiResponse.success("Restaurant approved and is now live!",
                restaurantService.approveRestaurant(restaurantId)));
    }
}
