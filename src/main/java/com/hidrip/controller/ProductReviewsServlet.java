package com.hidrip.controller;

import java.io.IOException;
import com.hidrip.dao.ReviewDAO;
import com.hidrip.dao.impl.ReviewDAOImpl;
import com.hidrip.model.ProductReview;
import com.hidrip.model.User;
import com.hidrip.util.ValidationUtil;
import com.hidrip.util.XSSUtils;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/product-reviews")
public class ProductReviewsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ReviewDAO reviewDAO;

    @Override
    public void init() {
        reviewDAO = new ReviewDAOImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (user = (User) (session != null ? session.getAttribute("loggedInUser") : null));
        
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing review action");
            return;
        }

        try {
            if ("add".equalsIgnoreCase(action)) {
                handleAddReview(request, response, user);
            } else if ("update".equalsIgnoreCase(action)) {
                handleUpdateReview(request, response, user);
            } else if ("delete".equalsIgnoreCase(action)) {
                handleDeleteReview(request, response, user);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown review action");
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }

    private void handleAddReview(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String productIdStr = request.getParameter("productId");
        String ratingStr = request.getParameter("rating");
        String title = request.getParameter("reviewTitle");
        String text = request.getParameter("reviewText");

        if (ValidationUtil.isEmpty(productIdStr) || !ValidationUtil.isValidInt(productIdStr)) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        int productId = Integer.parseInt(productIdStr);

        // Core business logic: verified purchaser rule
        if (!reviewDAO.isVerifiedPurchaser(user.getUserId(), productId)) {
            sessionErrorRedirect(request, response, productId, "Only verified purchasers may review this product.");
            return;
        }

        // Core business logic: one review per product
        if (reviewDAO.getReviewByUserAndProduct(user.getUserId(), productId) != null) {
            sessionErrorRedirect(request, response, productId, "You have already reviewed this product. You can edit your existing review instead.");
            return;
        }

        // Input Validation
        if (ValidationUtil.isEmpty(ratingStr) || !ValidationUtil.isValidInt(ratingStr)) {
            sessionErrorRedirect(request, response, productId, "Rating value is required.");
            return;
        }

        int rating = Integer.parseInt(ratingStr);
        if (rating < 1 || rating > 5) {
            sessionErrorRedirect(request, response, productId, "Rating must be between 1 and 5 stars.");
            return;
        }

        if (ValidationUtil.isEmpty(title) || !ValidationUtil.isValidLength(title, 3, 150)) {
            sessionErrorRedirect(request, response, productId, "Review title must be between 3 and 150 characters.");
            return;
        }

        if (ValidationUtil.isEmpty(text) || !ValidationUtil.isValidLength(text, 10, 2000)) {
            sessionErrorRedirect(request, response, productId, "Review text must be between 10 and 2000 characters.");
            return;
        }

        // Escape outputs/inputs for XSS protection
        title = XSSUtils.escapeHtml(title.trim());
        text = XSSUtils.escapeHtml(text.trim());

        ProductReview review = new ProductReview();
        review.setProductId(productId);
        review.setUserId(user.getUserId());
        review.setRating(rating);
        review.setReviewTitle(title);
        review.setReviewText(text);

        if (reviewDAO.addReview(review)) {
            request.getSession().setAttribute("reviewSuccessMsg", "Your review has been submitted successfully!");
        } else {
            request.getSession().setAttribute("reviewErrorMsg", "Failed to submit review. Please try again.");
        }
        
        response.sendRedirect(request.getContextPath() + "/product-details?id=" + productId);
    }

    private void handleUpdateReview(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String reviewIdStr = request.getParameter("reviewId");
        String ratingStr = request.getParameter("rating");
        String title = request.getParameter("reviewTitle");
        String text = request.getParameter("reviewText");

        if (ValidationUtil.isEmpty(reviewIdStr) || !ValidationUtil.isValidInt(reviewIdStr)) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        int reviewId = Integer.parseInt(reviewIdStr);
        ProductReview existing = reviewDAO.getReviewById(reviewId);

        if (existing == null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        // Validate Ownership
        if (existing.getUserId() != user.getUserId()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You do not own this review");
            return;
        }

        // Input Validation
        if (ValidationUtil.isEmpty(ratingStr) || !ValidationUtil.isValidInt(ratingStr)) {
            sessionErrorRedirect(request, response, existing.getProductId(), "Rating value is required.");
            return;
        }

        int rating = Integer.parseInt(ratingStr);
        if (rating < 1 || rating > 5) {
            sessionErrorRedirect(request, response, existing.getProductId(), "Rating must be between 1 and 5 stars.");
            return;
        }

        if (ValidationUtil.isEmpty(title) || !ValidationUtil.isValidLength(title, 3, 150)) {
            sessionErrorRedirect(request, response, existing.getProductId(), "Review title must be between 3 and 150 characters.");
            return;
        }

        if (ValidationUtil.isEmpty(text) || !ValidationUtil.isValidLength(text, 10, 2000)) {
            sessionErrorRedirect(request, response, existing.getProductId(), "Review text must be between 10 and 2000 characters.");
            return;
        }

        // Escape HTML for XSS
        title = XSSUtils.escapeHtml(title.trim());
        text = XSSUtils.escapeHtml(text.trim());

        existing.setRating(rating);
        existing.setReviewTitle(title);
        existing.setReviewText(text);

        if (reviewDAO.updateReview(existing)) {
            request.getSession().setAttribute("reviewSuccessMsg", "Your review has been updated successfully!");
        } else {
            request.getSession().setAttribute("reviewErrorMsg", "Failed to update review. Please try again.");
        }

        response.sendRedirect(request.getContextPath() + "/product-details?id=" + existing.getProductId());
    }

    private void handleDeleteReview(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String reviewIdStr = request.getParameter("reviewId");

        if (ValidationUtil.isEmpty(reviewIdStr) || !ValidationUtil.isValidInt(reviewIdStr)) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        int reviewId = Integer.parseInt(reviewIdStr);
        ProductReview existing = reviewDAO.getReviewById(reviewId);

        if (existing == null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        // Validate Ownership
        if (existing.getUserId() != user.getUserId()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You do not own this review");
            return;
        }

        if (reviewDAO.deleteReview(reviewId)) {
            request.getSession().setAttribute("reviewSuccessMsg", "Your review has been deleted.");
        } else {
            request.getSession().setAttribute("reviewErrorMsg", "Failed to delete review.");
        }

        response.sendRedirect(request.getContextPath() + "/product-details?id=" + existing.getProductId());
    }

    private void sessionErrorRedirect(HttpServletRequest req, HttpServletResponse res, int productId, String errorMsg)
            throws IOException {
        req.getSession().setAttribute("reviewErrorMsg", errorMsg);
        res.sendRedirect(req.getContextPath() + "/product-details?id=" + productId);
    }
}
