package com.delulufoods.restaurant.dto.request;

import com.delulufoods.restaurant.entity.MenuItem;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MenuItemRequest {

    @NotBlank(message = "Item name is required")
    @Size(max = 150)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private Double price;

    @DecimalMin(value = "0.0", message = "Discounted price cannot be negative")
    private Double discountedPrice;

    private String imageUrl;

    private MenuItem.FoodType foodType = MenuItem.FoodType.VEG;

    private Boolean isAvailable = true;
    private Boolean isBestseller = false;

    @Min(value = 0)
    private Integer caloriesKcal;

    @Min(value = 1, message = "Prep time must be at least 1 minute")
    private Integer prepTimeMinutes = 15;

    private Integer displayOrder = 0;
}
