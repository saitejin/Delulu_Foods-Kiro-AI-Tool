package com.delulufoods.order.repository;

import com.delulufoods.order.entity.AppliedCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppliedCouponRepository extends JpaRepository<AppliedCoupon, Long> {

    long countByCustomerIdAndCouponCode(Long customerId, String couponCode);
}
