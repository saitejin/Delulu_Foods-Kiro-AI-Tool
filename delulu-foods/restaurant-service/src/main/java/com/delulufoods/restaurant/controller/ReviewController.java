package com.delulufoods.restaurant.controller;

import com.delulufoods.restaurant.dto.request.ReviewRequest;
import com.delulufoods.restaurant.dto.response.ApiResponse;
import com.delulufoods.restaurant.dto.response.ReviewResponse;
import com.delulufoods.restaurant.entity.RestaurantReview;
import com.delulufoods.restaurant.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Restaurant Reviews.
 *
 * Base URL: /api/v1/restaurants/{restaurantId}/reviews
 *
 * PUBLIC:
 *   GET    /                      - Get paginated reviews for a restaurant
 *
 * CUSTOMER (authenticated):
 *   POST   /                      - Submit a review for a completed order
 *
 * ADMIN:
 *   DELETE /{reviewId}            - Hide a review (soft delete)
 */
@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getReviews(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<ReviewResponse> reviews = reviewService
                .getRestaurantReviews(restaurantId,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(this::mapToResponse);

        return ResponseEntity.ok(ApiResponse.success("Reviews fetched.", reviews));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> submitReview(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @PathVariable Long restaurantId,
            @Valid @RequestBody ReviewRequest request) {

        RestaurantReview review = reviewService.submitReview(customerId, restaurantId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review submitted. Thank you for your feedback!", mapToResponse(review)));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<Void>> hideReview(
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long restaurantId,
            @PathVariable Long reviewId) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can remove reviews.", 403));
        }
        reviewService.hideReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Review hidden successfully."));
    }

    private ReviewResponse mapToResponse(RestaurantReview r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .restaurantId(r.getRestaurant().getId())
                .customerId(r.getCustomerId())
                .orderId(r.getOrderId())
                .rating(r.getRating())
                .reviewText(r.getReviewText())
                .isVisible(r.getIsVisible())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
