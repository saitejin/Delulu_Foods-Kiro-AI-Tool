package com.delulufoods.restaurant.service;

import com.delulufoods.restaurant.dto.request.ReviewRequest;
import com.delulufoods.restaurant.entity.Restaurant;
import com.delulufoods.restaurant.entity.RestaurantReview;
import com.delulufoods.restaurant.exception.RestaurantException;
import com.delulufoods.restaurant.repository.RestaurantRepository;
import com.delulufoods.restaurant.repository.RestaurantReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages customer reviews for restaurants.
 * A customer can review a restaurant only once per completed order.
 * After every new review, the restaurant's average rating is recalculated.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final RestaurantReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;

    // ─── Submit Review ────────────────────────────────────────────────────────

    public RestaurantReview submitReview(Long customerId, Long restaurantId, ReviewRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantException("Restaurant not found.", HttpStatus.NOT_FOUND));

        // One review per customer per order
        if (reviewRepository.existsByCustomerIdAndRestaurantIdAndOrderId(
                customerId, restaurantId, request.getOrderId())) {
            throw new RestaurantException(
                "You have already reviewed this restaurant for this order.", HttpStatus.CONFLICT);
        }

        RestaurantReview review = RestaurantReview.builder()
                .restaurant(restaurant)
                .customerId(customerId)
                .orderId(request.getOrderId())
                .rating(request.getRating())
                .reviewText(request.getReviewText())
                .isVisible(true)
                .build();

        RestaurantReview saved = reviewRepository.save(review);

        // Recalculate restaurant average rating
        recalculateRating(restaurant);

        log.info("Review submitted: restaurantId={}, customerId={}, rating={}",
                restaurantId, customerId, request.getRating());
        return saved;
    }

    // ─── Get Reviews for a Restaurant ────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<RestaurantReview> getRestaurantReviews(Long restaurantId, Pageable pageable) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantException("Restaurant not found.", HttpStatus.NOT_FOUND));

        return reviewRepository.findByRestaurantAndIsVisibleOrderByCreatedAtDesc(
                restaurant, true, pageable);
    }

    // ─── Admin: Hide a Review ─────────────────────────────────────────────────

    public void hideReview(Long reviewId) {
        RestaurantReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RestaurantException("Review not found.", HttpStatus.NOT_FOUND));

        review.setIsVisible(false);
        reviewRepository.save(review);

        // Recalculate after hiding
        recalculateRating(review.getRestaurant());
    }

    // ─── Private: Recalculate Restaurant Rating ───────────────────────────────

    private void recalculateRating(Restaurant restaurant) {
        Double avgRating = reviewRepository.calculateAverageRating(restaurant);
        Long count       = reviewRepository.countVisibleReviews(restaurant);

        restaurant.setRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        restaurant.setTotalRatings(count != null ? count.intValue() : 0);
        restaurantRepository.save(restaurant);
    }
}
