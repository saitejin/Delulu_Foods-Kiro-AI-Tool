package com.delulufoods.restaurant.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalTime;

@Data
public class RestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotBlank(message = "Cuisine type is required")
    private String cuisineType;

    @NotBlank(message = "Address is required")
    private String addressLine;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Enter a valid 6-digit pincode")
    private String pincode;

    private Double latitude;
    private Double longitude;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit phone number")
    private String phone;

    @Email(message = "Enter a valid email address")
    private String email;

    @Min(value = 10, message = "Delivery time must be at least 10 minutes")
    @Max(value = 120, message = "Delivery time cannot exceed 120 minutes")
    private Integer avgDeliveryTimeMinutes = 30;

    @Min(value = 0, message = "Minimum order value cannot be negative")
    private Double minimumOrderValue = 99.0;

    @Min(value = 0, message = "Delivery fee cannot be negative")
    private Double deliveryFee = 30.0;

    private LocalTime opensAt;
    private LocalTime closesAt;
    private Boolean isVegOnly = false;
}
