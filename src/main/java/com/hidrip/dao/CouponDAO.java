package com.hidrip.dao;

import java.util.List;
import com.hidrip.model.Coupon;

public interface CouponDAO {
    boolean createCoupon(Coupon coupon);
    boolean updateCoupon(Coupon coupon);
    boolean deleteCoupon(int couponId);
    boolean activateCoupon(int couponId);
    boolean deactivateCoupon(int couponId);
    Coupon findByCode(String code);
    List<Coupon> getAllCoupons();
    String validateCoupon(String code, double orderTotal);
    boolean incrementUsage(String code);
    double calculateDiscount(Coupon coupon, double orderTotal);
}
