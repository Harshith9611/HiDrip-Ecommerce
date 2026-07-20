package com.hidrip.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.ReviewDAO;
import com.hidrip.dao.impl.ProductDAOImpl;
import com.hidrip.dao.impl.ReviewDAOImpl;
import com.hidrip.model.Product;
import com.hidrip.model.ProductReview;
import com.hidrip.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/product-details")
public class ProductDetailsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty() || !com.hidrip.util.ValidationUtil.isValidInt(idParam)) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        int productId = Integer.parseInt(idParam);

        ProductDAO productDAO = new ProductDAOImpl();
        Product product = productDAO.getProductById(productId);

        if (product == null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        // Fetch Category
        com.hidrip.dao.CategoryDAO categoryDAO = new com.hidrip.dao.impl.CategoryDAOImpl();
        com.hidrip.model.Category category = categoryDAO.getCategoryById(product.getCategoryId());

        // Manage Recently Viewed in Session
        com.hidrip.util.RecentlyViewedManager rvm = null;
        HttpSession session = request.getSession(true);
        if (session != null) {
            rvm = (com.hidrip.util.RecentlyViewedManager) session.getAttribute("recentlyViewedManager");
            if (rvm == null) {
                rvm = new com.hidrip.util.RecentlyViewedManager();
                session.setAttribute("recentlyViewedManager", rvm);
            }
            rvm.addProduct(productId);
        }

        // Fetch Sizes
        List<com.hidrip.model.ProductSize> sizes = productDAO.getSizesByProductId(productId);

        // Load Recently Viewed Products (excluding current)
        List<Product> recentlyViewedProducts = new java.util.ArrayList<>();
        if (rvm != null) {
            List<Integer> rvIds = rvm.getRecentlyViewed();
            rvIds.remove(Integer.valueOf(productId));
            if (!rvIds.isEmpty()) {
                recentlyViewedProducts = productDAO.getProductsByIds(rvIds);
            }
        }

        // Load Related Products (limit 8, priority categories/brands)
        List<Product> relatedProducts = productDAO.getRelatedProducts(productId, product.getCategoryId(), product.getBrand());

        // Load Customers Also Bought (limit 8)
        List<Product> alsoBoughtProducts = productDAO.getCustomersAlsoBought(productId);

        // Fetch Reviews and Ratings (Phase 5.1)
        ReviewDAO reviewDAO = new ReviewDAOImpl();
        
        // Sorting
        String sortBy = request.getParameter("sortBy");
        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = "newest";
        }
        
        List<ProductReview> reviews = reviewDAO.getReviewsByProductId(productId, sortBy, false);
        double averageRating = reviewDAO.getAverageRating(productId);
        int totalReviews = reviewDAO.getTotalReviews(productId);
        Map<Integer, Integer> ratingDistribution = reviewDAO.getRatingDistribution(productId);

        // User specific review check
        User loggedInUser = (loggedInUser = (User) (session != null ? session.getAttribute("loggedInUser") : null));
        
        boolean isVerifiedPurchaser = false;
        ProductReview userReview = null;
        
        if (loggedInUser != null) {
            isVerifiedPurchaser = reviewDAO.isVerifiedPurchaser(loggedInUser.getUserId(), productId);
            userReview = reviewDAO.getReviewByUserAndProduct(loggedInUser.getUserId(), productId);
        }

        // Set request attributes
        request.setAttribute("product", product);
        request.setAttribute("category", category);
        request.setAttribute("sizes", sizes);
        request.setAttribute("recentlyViewedProducts", recentlyViewedProducts);
        request.setAttribute("relatedProducts", relatedProducts);
        request.setAttribute("alsoBoughtProducts", alsoBoughtProducts);
        
        // Reviews properties
        request.setAttribute("reviews", reviews);
        request.setAttribute("averageRating", averageRating);
        request.setAttribute("totalReviews", totalReviews);
        request.setAttribute("ratingDistribution", ratingDistribution);
        request.setAttribute("isVerifiedPurchaser", isVerifiedPurchaser);
        request.setAttribute("userReview", userReview);
        request.setAttribute("currentSort", sortBy);

        // FORWARD TO JSP
        request.getRequestDispatcher("/WEB-INF/views/product-details.jsp").forward(request, response);
    }

}
