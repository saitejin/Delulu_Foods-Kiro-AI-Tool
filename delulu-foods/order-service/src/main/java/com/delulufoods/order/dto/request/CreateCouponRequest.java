package com.delulufoods.order.dto.request;

import com.delulufoods.order.entity.Coupon;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateCouponRequest {

    @NotBlank(message = "Coupon code is required")
    @Size(min = 3, max = 30, message = "Code must be 3–30 characters")
    private String code;

    @Size(max = 200)
    private String description;

    @NotNull(message = "Coupon type is required")
    private Coupon.CouponType couponType;

    @NotNull(message = "Discount value is required")
    @DecimalMin(value = "0.01", message = "Discount value must be positive")
    private Double discountValue;

    @DecimalMin(value = "0.0")
    private Double maxDiscountAmount;

    @DecimalMin(value = "0.0")
    private Double minimumOrderValue = 0.0;

    @Min(value = 1)
    private Integer totalUsageLimit;

    @Min(value = 1)
    private Integer perUserUsageLimit = 1;

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private Long applicableRestaurantId;
}
