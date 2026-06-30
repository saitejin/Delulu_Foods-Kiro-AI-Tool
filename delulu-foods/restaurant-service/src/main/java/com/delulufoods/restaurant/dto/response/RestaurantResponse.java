package com.delulufoods.restaurant.dto.response;

import com.delulufoods.restaurant.entity.Restaurant;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class RestaurantResponse {

    private Long id;
    private Long ownerId;
    private String name;
    private String description;
    private String cuisineType;
    private String addressLine;
    private String city;
    private String state;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String email;
    private String logoUrl;
    private String coverImageUrl;
    private Integer avgDeliveryTimeMinutes;
    private Double minimumOrderValue;
    private Double deliveryFee;
    private Double rating;
    private Integer totalRatings;
    private LocalTime opensAt;
    private LocalTime closesAt;
    private Restaurant.RestaurantStatus status;
    private Boolean isVegOnly;
    private Boolean isCurrentlyOpen;
    private List<MenuCategoryResponse> menuCategories;
    private LocalDateTime createdAt;
}
