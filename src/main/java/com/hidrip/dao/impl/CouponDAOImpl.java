package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import com.hidrip.dao.CouponDAO;
import com.hidrip.model.Coupon;
import com.hidrip.util.DBConnection;

public class CouponDAOImpl implements CouponDAO {

    private Coupon mapCoupon(ResultSet rs) throws Exception {
        Coupon coupon = new Coupon();
        coupon.setCouponId(rs.getInt("coupon_id"));
        coupon.setCouponCode(rs.getString("coupon_code"));
        coupon.setCouponName(rs.getString("coupon_name"));
        coupon.setDescription(rs.getString("description"));
        coupon.setDiscountType(rs.getString("discount_type"));
        coupon.setDiscountValue(rs.getDouble("discount_value"));
        coupon.setMinimumOrderAmount(rs.getDouble("minimum_order_amount"));
        double maxDisc = rs.getDouble("maximum_discount");
        coupon.setMaximumDiscount(rs.wasNull() ? null : maxDisc);
        coupon.setStartDate(rs.getDate("start_date"));
        coupon.setExpiryDate(rs.getDate("expiry_date"));
        int usageLim = rs.getInt("usage_limit");
        coupon.setUsageLimit(rs.wasNull() ? null : usageLim);
        coupon.setUsedCount(rs.getInt("used_count"));
        coupon.setIsActive(rs.getInt("is_active"));
        return coupon;
    }

    @Override
    public boolean createCoupon(Coupon coupon) {
        String sql = "INSERT INTO coupon_codes (coupon_code, coupon_name, description, discount_type, " +
                     "discount_value, minimum_order_amount, maximum_discount, start_date, expiry_date, usage_limit, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, coupon.getCouponCode());
            ps.setString(2, coupon.getCouponName());
            ps.setString(3, coupon.getDescription());
            ps.setString(4, coupon.getDiscountType());
            ps.setDouble(5, coupon.getDiscountValue());
            ps.setDouble(6, coupon.getMinimumOrderAmount());
            if (coupon.getMaximumDiscount() != null) {
                ps.setDouble(7, coupon.getMaximumDiscount());
            } else {
                ps.setNull(7, Types.DECIMAL);
            }
            ps.setDate(8, coupon.getStartDate());
            ps.setDate(9, coupon.getExpiryDate());
            if (coupon.getUsageLimit() != null) {
                ps.setInt(10, coupon.getUsageLimit());
            } else {
                ps.setNull(10, Types.INTEGER);
            }
            ps.setInt(11, coupon.getIsActive());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean updateCoupon(Coupon coupon) {
        String sql = "UPDATE coupon_codes SET coupon_code=?, coupon_name=?, description=?, discount_type=?, " +
                     "discount_value=?, minimum_order_amount=?, maximum_discount=?, start_date=?, expiry_date=?, usage_limit=?, is_active=? " +
                     "WHERE coupon_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, coupon.getCouponCode());
            ps.setString(2, coupon.getCouponName());
            ps.setString(3, coupon.getDescription());
            ps.setString(4, coupon.getDiscountType());
            ps.setDouble(5, coupon.getDiscountValue());
            ps.setDouble(6, coupon.getMinimumOrderAmount());
            if (coupon.getMaximumDiscount() != null) {
                ps.setDouble(7, coupon.getMaximumDiscount());
            } else {
                ps.setNull(7, Types.DECIMAL);
            }
            ps.setDate(8, coupon.getStartDate());
            ps.setDate(9, coupon.getExpiryDate());
            if (coupon.getUsageLimit() != null) {
                ps.setInt(10, coupon.getUsageLimit());
            } else {
                ps.setNull(10, Types.INTEGER);
            }
            ps.setInt(11, coupon.getIsActive());
            ps.setInt(12, coupon.getCouponId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean deleteCoupon(int couponId) {
        String sql = "DELETE FROM coupon_codes WHERE coupon_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, couponId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean activateCoupon(int couponId) {
        String sql = "UPDATE coupon_codes SET is_active=1 WHERE coupon_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, couponId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean deactivateCoupon(int couponId) {
        String sql = "UPDATE coupon_codes SET is_active=0 WHERE coupon_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, couponId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public Coupon findByCode(String code) {
        String sql = "SELECT * FROM coupon_codes WHERE coupon_code=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCoupon(rs);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return null;
    }

    @Override
    public List<Coupon> getAllCoupons() {
        List<Coupon> coupons = new ArrayList<>();
        String sql = "SELECT * FROM coupon_codes ORDER BY coupon_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                coupons.add(mapCoupon(rs));
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return coupons;
    }

    @Override
    public String validateCoupon(String code, double orderTotal) {
        if (code == null || code.trim().isEmpty()) {
            return "Promo code cannot be empty.";
        }
        Coupon coupon = findByCode(code.trim().toUpperCase());
        if (coupon == null) {
            return "Invalid coupon code.";
        }
        if (coupon.getIsActive() != 1) {
            return "Coupon code is inactive.";
        }
        
        java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
        if (coupon.getStartDate() != null && today.before(coupon.getStartDate())) {
            return "Coupon promotion has not started yet.";
        }
        if (coupon.getExpiryDate() != null && today.after(coupon.getExpiryDate())) {
            return "Coupon code has expired.";
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            return "Coupon usage limit has been reached.";
        }
        if (orderTotal < coupon.getMinimumOrderAmount()) {
            return "Minimum order amount of ₹" + (int)coupon.getMinimumOrderAmount() + " not met.";
        }
        return null; // Valid!
    }

    @Override
    public boolean incrementUsage(String code) {
        String sql = "UPDATE coupon_codes SET used_count = used_count + 1 WHERE coupon_code=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public double calculateDiscount(Coupon coupon, double orderTotal) {
        if (coupon == null) return 0.0;
        
        double discount = 0.0;
        if ("PERCENTAGE".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = orderTotal * (coupon.getDiscountValue() / 100.0);
            if (coupon.getMaximumDiscount() != null && discount > coupon.getMaximumDiscount()) {
                discount = coupon.getMaximumDiscount();
            }
        } else if ("FLAT".equalsIgnoreCase(coupon.getDiscountType())) {
            discount = coupon.getDiscountValue();
        }
        
        // Discount cannot exceed the total order cost
        return Math.min(discount, orderTotal);
    }
}
