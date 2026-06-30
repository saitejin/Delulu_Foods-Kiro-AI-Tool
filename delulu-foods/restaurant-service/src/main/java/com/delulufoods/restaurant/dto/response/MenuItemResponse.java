package com.delulufoods.restaurant.dto.response;

import com.delulufoods.restaurant.entity.MenuItem;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MenuItemResponse {
    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private Double price;
    private Double discountedPrice;
    private Double effectivePrice;
    private String imageUrl;
    private MenuItem.FoodType foodType;
    private Boolean isAvailable;
    private Boolean isBestseller;
    private Integer caloriesKcal;
    private Integer prepTimeMinutes;
    private Double rating;
    private Integer totalRatings;
    private Integer displayOrder;
}
