package com.delulufoods.restaurant.service;

import com.delulufoods.restaurant.dto.request.RestaurantRequest;
import com.delulufoods.restaurant.dto.response.RestaurantResponse;
import com.delulufoods.restaurant.entity.Restaurant;
import com.delulufoods.restaurant.exception.RestaurantException;
import com.delulufoods.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    // ─── Chef: Register a new restaurant ─────────────────────────────────────

    public RestaurantResponse registerRestaurant(Long ownerId, RestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .ownerId(ownerId)
                .name(request.getName().trim())
                .description(request.getDescription())
                .cuisineType(request.getCuisineType())
                .addressLine(request.getAddressLine())
                .city(request.getCity().trim())
                .state(request.getState())
                .pincode(request.getPincode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone(request.getPhone())
                .email(request.getEmail())
                .avgDeliveryTimeMinutes(request.getAvgDeliveryTimeMinutes())
                .minimumOrderValue(request.getMinimumOrderValue())
                .deliveryFee(request.getDeliveryFee())
                .opensAt(request.getOpensAt())
                .closesAt(request.getClosesAt())
                .isVegOnly(request.getIsVegOnly())
                .status(Restaurant.RestaurantStatus.PENDING_APPROVAL)
                .build();

        restaurant = restaurantRepository.save(restaurant);
        log.info("Restaurant registered: name={}, ownerId={}", restaurant.getName(), ownerId);
        return mapToResponse(restaurant, false);
    }

    // ─── Chef: Update own restaurant ─────────────────────────────────────────

    public RestaurantResponse updateRestaurant(Long ownerId, Long restaurantId, RestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId)
                .orElseThrow(() -> new RestaurantException(
                        "Restaurant not found or you don't have permission to edit it.",
                        HttpStatus.FORBIDDEN));

        restaurant.setName(request.getName().trim());
        restaurant.setDescription(request.getDescription());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setAddressLine(request.getAddressLine());
        restaurant.setCity(request.getCity().trim());
        restaurant.setState(request.getState());
        restaurant.setPincode(request.getPincode());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setAvgDeliveryTimeMinutes(request.getAvgDeliveryTimeMinutes());
        restaurant.setMinimumOrderValue(request.getMinimumOrderValue());
        restaurant.setDeliveryFee(request.getDeliveryFee());
        restaurant.setOpensAt(request.getOpensAt());
        restaurant.setClosesAt(request.getClosesAt());
        restaurant.setIsVegOnly(request.getIsVegOnly());

        return mapToResponse(restaurantRepository.save(restaurant), false);
    }

    // ─── Chef: Toggle open/close status ──────────────────────────────────────

    public RestaurantResponse toggleStatus(Long ownerId, Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId)
                .orElseThrow(() -> new RestaurantException(
                        "Restaurant not found.", HttpStatus.NOT_FOUND));

        if (restaurant.getStatus() == Restaurant.RestaurantStatus.ACTIVE) {
            restaurant.setStatus(Restaurant.RestaurantStatus.TEMPORARILY_CLOSED);
        } else if (restaurant.getStatus() == Restaurant.RestaurantStatus.TEMPORARILY_CLOSED) {
            restaurant.setStatus(Restaurant.RestaurantStatus.ACTIVE);
        } else {
            throw new RestaurantException(
                    "Cannot toggle status for a restaurant with status: " + restaurant.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }
        return mapToResponse(restaurantRepository.save(restaurant), false);
    }

    // ─── Admin: Approve a restaurant ─────────────────────────────────────────

    public RestaurantResponse approveRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantException("Restaurant not found.", HttpStatus.NOT_FOUND));

        restaurant.setStatus(Restaurant.RestaurantStatus.ACTIVE);
        return mapToResponse(restaurantRepository.save(restaurant), false);
    }

    // ─── Public: Browse restaurants ──────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<RestaurantResponse> browseRestaurants(String city, Pageable pageable) {
        return restaurantRepository
                .findByCityIgnoreCaseAndStatus(city, Restaurant.RestaurantStatus.ACTIVE, pageable)
                .map(r -> mapToResponse(r, false));
    }

    @Transactional(readOnly = true)
    public Page<RestaurantResponse> searchRestaurants(String city, String query, Pageable pageable) {
        return restaurantRepository.searchRestaurants(city, query, pageable)
                .map(r -> mapToResponse(r, false));
    }

    @Transactional(readOnly = true)
    public Page<RestaurantResponse> getTopRated(String city, Pageable pageable) {
        return restaurantRepository.findTopRatedInCity(city, pageable)
                .map(r -> mapToResponse(r, false));
    }

    // ─── Get restaurant with full menu ───────────────────────────────────────

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantWithMenu(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findByIdWithMenu(restaurantId)
                .orElseThrow(() -> new RestaurantException("Restaurant not found.", HttpStatus.NOT_FOUND));
        return mapToResponse(restaurant, true);
    }

    // ─── Chef: Get own restaurants ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getMyRestaurants(Long ownerId) {
        return restaurantRepository.findByOwnerId(ownerId)
                .stream().map(r -> mapToResponse(r, false)).collect(Collectors.toList());
    }

    // ─── Mapper ──────────────────────────────────────────────────────────────

    public RestaurantResponse mapToResponse(Restaurant r, boolean includeMenu) {
        var builder = RestaurantResponse.builder()
                .id(r.getId())
                .ownerId(r.getOwnerId())
                .name(r.getName())
                .description(r.getDescription())
                .cuisineType(r.getCuisineType())
                .addressLine(r.getAddressLine())
                .city(r.getCity())
                .state(r.getState())
                .pincode(r.getPincode())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .phone(r.getPhone())
                .email(r.getEmail())
                .logoUrl(r.getLogoUrl())
                .coverImageUrl(r.getCoverImageUrl())
                .avgDeliveryTimeMinutes(r.getAvgDeliveryTimeMinutes())
                .minimumOrderValue(r.getMinimumOrderValue())
                .deliveryFee(r.getDeliveryFee())
                .rating(r.getRating())
                .totalRatings(r.getTotalRatings())
                .opensAt(r.getOpensAt())
                .closesAt(r.getClosesAt())
                .status(r.getStatus())
                .isVegOnly(r.getIsVegOnly())
                .isCurrentlyOpen(r.isOpen())
                .createdAt(r.getCreatedAt());

        if (includeMenu) {
            builder.menuCategories(
                r.getMenuCategories().stream()
                    .filter(c -> Boolean.TRUE.equals(c.getIsActive()))
                    .sorted((a, b) -> a.getDisplayOrder() - b.getDisplayOrder())
                    .map(c -> com.delulufoods.restaurant.dto.response.MenuCategoryResponse.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .description(c.getDescription())
                        .displayOrder(c.getDisplayOrder())
                        .isActive(c.getIsActive())
                        .items(c.getItems().stream()
                            .filter(i -> Boolean.TRUE.equals(i.getIsAvailable()))
                            .sorted((a, b) -> a.getDisplayOrder() - b.getDisplayOrder())
                            .map(i -> com.delulufoods.restaurant.dto.response.MenuItemResponse.builder()
                                .id(i.getId())
                                .categoryId(c.getId())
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
                                .build())
                            .collect(Collectors.toList()))
                        .build())
                    .collect(Collectors.toList())
            );
        }

        return builder.build();
    }
}
