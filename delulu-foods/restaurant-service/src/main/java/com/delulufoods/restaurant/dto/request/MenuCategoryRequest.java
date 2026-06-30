package com.delulufoods.restaurant.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MenuCategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;
    private Integer displayOrder = 0;
    private Boolean isActive = true;
}
