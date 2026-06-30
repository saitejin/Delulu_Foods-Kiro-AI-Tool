package com.delulufoods.order.controller;

import com.delulufoods.order.dto.request.CreateCouponRequest;
import com.delulufoods.order.dto.response.ApiResponse;
import com.delulufoods.order.entity.Coupon;
import com.delulufoods.order.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Coupon operations.
 *
 * Base URL: /api/v1/coupons
 *
 * PUBLIC:
 *   GET    /active              - View all active coupons
 *   GET    /validate            - Validate a coupon code before checkout
 *
 * ADMIN:
 *   POST   /                   - Create a new coupon
 *   PUT    /{couponId}/toggle  - Enable / disable a coupon
 */
@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Coupon>>> getActiveCoupons() {
        return ResponseEntity.ok(ApiResponse.success("Active coupons.", couponService.getActiveCoupons()));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateCoupon(
            @RequestHeader("X-Delulu-User-Id") Long customerId,
            @RequestParam String code,
            @RequestParam Double subtotal,
            @RequestParam Double deliveryFee,
            @RequestParam Long restaurantId) {

        double discount = couponService.validateAndCalculate(
                code, customerId, subtotal, deliveryFee, restaurantId);

        return ResponseEntity.ok(ApiResponse.success("Coupon is valid!",
                Map.of("couponCode", code, "discountAmount", discount)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Coupon>> createCoupon(
            @RequestHeader("X-Delulu-User-Role") String role,
            @Valid @RequestBody CreateCouponRequest request) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can create coupons.", 403));
        }

        Coupon coupon = Coupon.builder()
                .code(request.getCode())
                .description(request.getDescription())
                .couponType(request.getCouponType())
                .discountValue(request.getDiscountValue())
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .minimumOrderValue(request.getMinimumOrderValue())
                .totalUsageLimit(request.getTotalUsageLimit())
                .perUserUsageLimit(request.getPerUserUsageLimit())
                .validFrom(request.getValidFrom())
                .validUntil(request.getValidUntil())
                .applicableRestaurantId(request.getApplicableRestaurantId())
                .isActive(true)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Coupon created successfully.", couponService.createCoupon(coupon)));
    }

    @PutMapping("/{couponId}/toggle")
    public ResponseEntity<ApiResponse<Coupon>> toggleCoupon(
            @RequestHeader("X-Delulu-User-Role") String role,
            @PathVariable Long couponId) {

        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Admin access required.", 403));
        }
        return ResponseEntity.ok(ApiResponse.success("Coupon status toggled.",
                couponService.toggleCoupon(couponId)));
    }
}
