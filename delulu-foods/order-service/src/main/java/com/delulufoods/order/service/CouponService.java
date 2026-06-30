package com.delulufoods.order.service;

import com.delulufoods.order.entity.Coupon;
import com.delulufoods.order.exception.OrderException;
import com.delulufoods.order.repository.AppliedCouponRepository;
import com.delulufoods.order.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages coupon validation, application, and admin CRUD operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CouponService {

    private final CouponRepository couponRepository;
    private final AppliedCouponRepository appliedCouponRepository;

    // ─── Admin: Create Coupon ─────────────────────────────────────────────────

    public Coupon createCoupon(Coupon coupon) {
        if (couponRepository.findByCodeIgnoreCase(coupon.getCode()).isPresent()) {
            throw new OrderException(
                "Coupon code '" + coupon.getCode() + "' already exists.", HttpStatus.CONFLICT);
        }
        coupon.setCode(coupon.getCode().toUpperCase().trim());
        return couponRepository.save(coupon);
    }

    // ─── Admin: Toggle Active Status ─────────────────────────────────────────

    public Coupon toggleCoupon(Long couponId) {
        Coupon coupon = getCouponById(couponId);
        coupon.setIsActive(!coupon.getIsActive());
        return couponRepository.save(coupon);
    }

    // ─── Validate Coupon (called at checkout) ────────────────────────────────

    /**
     * Validates a coupon code for a specific customer and order.
     * Returns the calculated discount amount if valid.
     *
     * @param code         coupon code entered by customer
     * @param customerId   customer applying the coupon
     * @param subtotal     cart subtotal before discounts
     * @param deliveryFee  delivery fee (needed for FREE_DELIVERY coupons)
     * @param restaurantId the restaurant the order is from
     * @return the discount amount to apply
     */
    @Transactional(readOnly = true)
    public double validateAndCalculate(String code, Long customerId,
                                       Double subtotal, Double deliveryFee, Long restaurantId) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new OrderException(
                    "Coupon code '" + code + "' is invalid or does not exist.", HttpStatus.BAD_REQUEST));

        if (!coupon.isValid()) {
            throw new OrderException(
                "This coupon is expired or no longer available.", HttpStatus.BAD_REQUEST);
        }

        if (subtotal < coupon.getMinimumOrderValue()) {
            throw new OrderException(
                String.format("This coupon requires a minimum order value of ₹%.0f.",
                    coupon.getMinimumOrderValue()), HttpStatus.BAD_REQUEST);
        }

        // Restaurant-specific coupon check
        if (coupon.getApplicableRestaurantId() != null
                && !coupon.getApplicableRestaurantId().equals(restaurantId)) {
            throw new OrderException(
                "This coupon is not valid for the selected restaurant.", HttpStatus.BAD_REQUEST);
        }

        // Per-user usage limit check
        long timesUsed = appliedCouponRepository
                .countByCustomerIdAndCouponCode(customerId, coupon.getCode());
        if (timesUsed >= coupon.getPerUserUsageLimit()) {
            throw new OrderException(
                "You have already used this coupon the maximum number of times.", HttpStatus.BAD_REQUEST);
        }

        return coupon.calculateDiscount(subtotal, deliveryFee);
    }

    // ─── Public: List Active Coupons ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Coupon> getActiveCoupons() {
        return couponRepository.findByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new OrderException("Coupon not found.", HttpStatus.NOT_FOUND));
    }

    // ─── Internal: Mark coupon as used after order is placed ─────────────────

    public void markCouponUsed(String code) {
        couponRepository.incrementUsageCount(code);
    }

    // ─── Private Helper ───────────────────────────────────────────────────────

    private Coupon getCouponById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new OrderException("Coupon not found.", HttpStatus.NOT_FOUND));
    }
}
