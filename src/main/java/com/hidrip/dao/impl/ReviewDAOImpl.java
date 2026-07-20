package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hidrip.dao.ReviewDAO;
import com.hidrip.model.ProductReview;
import com.hidrip.util.DBConnection;

public class ReviewDAOImpl implements ReviewDAO {

    @Override
    public boolean addReview(ProductReview review) {
        String sql = "INSERT INTO product_reviews (product_id, user_id, rating, review_title, review_text) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, review.getProductId());
            ps.setInt(2, review.getUserId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getReviewTitle());
            ps.setString(5, review.getReviewText());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean updateReview(ProductReview review) {
        String sql = "UPDATE product_reviews SET rating = ?, review_title = ?, review_text = ?, updated_at = CURRENT_TIMESTAMP WHERE review_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, review.getRating());
            ps.setString(2, review.getReviewTitle());
            ps.setString(3, review.getReviewText());
            ps.setInt(4, review.getReviewId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean deleteReview(int reviewId) {
        String sql = "DELETE FROM product_reviews WHERE review_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean setReviewActiveStatus(int reviewId, boolean isActive) {
        String sql = "UPDATE product_reviews SET is_active = ? WHERE review_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, isActive ? 1 : 0);
            ps.setInt(2, reviewId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public ProductReview getReviewById(int reviewId) {
        String sql = "SELECT r.*, u.full_name AS reviewer_name FROM product_reviews r " +
                     "JOIN users u ON r.user_id = u.user_id WHERE r.review_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToReview(rs);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return null;
    }

    @Override
    public ProductReview getReviewByUserAndProduct(int userId, int productId) {
        String sql = "SELECT r.*, u.full_name AS reviewer_name FROM product_reviews r " +
                     "JOIN users u ON r.user_id = u.user_id WHERE r.user_id = ? AND r.product_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToReview(rs);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return null;
    }

    @Override
    public List<ProductReview> getReviewsByProductId(int productId, String sortBy, boolean includeInactive) {
        List<ProductReview> list = new ArrayList<>();
        
        String sql = "SELECT r.*, u.full_name AS reviewer_name, " +
                     "(SELECT COUNT(*) FROM orders o JOIN order_items oi ON o.order_id = oi.order_id WHERE o.user_id = r.user_id AND oi.product_id = r.product_id AND o.order_status = 'DELIVERED') AS verified_count " +
                     "FROM product_reviews r " +
                     "JOIN users u ON r.user_id = u.user_id " +
                     "WHERE r.product_id = ? ";
        
        if (!includeInactive) {
            sql += "AND r.is_active = 1 ";
        }
        
        if ("oldest".equalsIgnoreCase(sortBy)) {
            sql += "ORDER BY r.created_at ASC";
        } else if ("highest".equalsIgnoreCase(sortBy)) {
            sql += "ORDER BY r.rating DESC";
        } else if ("lowest".equalsIgnoreCase(sortBy)) {
            sql += "ORDER BY r.rating ASC";
        } else {
            sql += "ORDER BY r.created_at DESC";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductReview review = mapRowToReview(rs);
                    review.setVerifiedPurchase(rs.getInt("verified_count") > 0);
                    list.add(review);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return list;
    }

    @Override
    public List<ProductReview> getAllReviews() {
        List<ProductReview> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name AS reviewer_name, p.product_name AS product_name, " +
                     "(SELECT COUNT(*) FROM orders o JOIN order_items oi ON o.order_id = oi.order_id WHERE o.user_id = r.user_id AND oi.product_id = r.product_id AND o.order_status = 'DELIVERED') AS verified_count " +
                     "FROM product_reviews r " +
                     "JOIN users u ON r.user_id = u.user_id " +
                     "JOIN products p ON r.product_id = p.product_id " +
                     "ORDER BY r.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProductReview review = mapRowToReview(rs);
                review.setProductName(rs.getString("product_name"));
                review.setVerifiedPurchase(rs.getInt("verified_count") > 0);
                list.add(review);
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return list;
    }

    @Override
    public boolean isVerifiedPurchaser(int userId, int productId) {
        String sql = "SELECT COUNT(*) FROM orders o JOIN order_items oi ON o.order_id = oi.order_id " +
                     "WHERE o.user_id = ? AND oi.product_id = ? AND o.order_status = 'DELIVERED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public double getAverageRating(int productId) {
        String sql = "SELECT AVG(rating) FROM product_reviews WHERE product_id = ? AND is_active = 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double avg = rs.getDouble(1);
                    return Math.round(avg * 10.0) / 10.0;
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return 0.0;
    }

    @Override
    public Map<Integer, Integer> getRatingDistribution(int productId) {
        Map<Integer, Integer> distribution = new HashMap<>();
        // Initialize all ratings 1-5 with 0 count
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        String sql = "SELECT rating, COUNT(*) FROM product_reviews WHERE product_id = ? AND is_active = 1 GROUP BY rating";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    distribution.put(rs.getInt(1), rs.getInt(2));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return distribution;
    }

    @Override
    public int getTotalReviews(int productId) {
        String sql = "SELECT COUNT(*) FROM product_reviews WHERE product_id = ? AND is_active = 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return 0;
    }

    private ProductReview mapRowToReview(ResultSet rs) throws Exception {
        ProductReview review = new ProductReview();
        review.setReviewId(rs.getInt("review_id"));
        review.setProductId(rs.getInt("product_id"));
        review.setUserId(rs.getInt("user_id"));
        review.setRating(rs.getInt("rating"));
        review.setReviewTitle(rs.getString("review_title"));
        review.setReviewText(rs.getString("review_text"));
        review.setActive(rs.getInt("is_active") == 1);
        review.setCreatedAt(rs.getTimestamp("created_at"));
        review.setUpdatedAt(rs.getTimestamp("updated_at"));
        try {
            review.setReviewerName(rs.getString("reviewer_name"));
        } catch (Exception e) {
            // Ignore if column not found
        }
        return review;
    }
}
