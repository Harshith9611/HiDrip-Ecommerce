package com.hidrip.dao;

import java.util.List;
import java.util.Map;
import com.hidrip.model.ProductReview;

public interface ReviewDAO {
    boolean addReview(ProductReview review);
    boolean updateReview(ProductReview review);
    boolean deleteReview(int reviewId);
    boolean setReviewActiveStatus(int reviewId, boolean isActive);
    ProductReview getReviewById(int reviewId);
    ProductReview getReviewByUserAndProduct(int userId, int productId);
    List<ProductReview> getReviewsByProductId(int productId, String sortBy, boolean includeInactive);
    List<ProductReview> getAllReviews();
    boolean isVerifiedPurchaser(int userId, int productId);
    double getAverageRating(int productId);
    Map<Integer, Integer> getRatingDistribution(int productId);
    int getTotalReviews(int productId);
}
