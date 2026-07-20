package com.hidrip.controller;

import java.io.IOException;
import java.util.List;
import com.hidrip.dao.ReviewDAO;
import com.hidrip.dao.impl.ReviewDAOImpl;
import com.hidrip.model.ProductReview;
import com.hidrip.model.User;
import com.hidrip.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/reviews")
public class AdminReviewsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ReviewDAO reviewDAO;

    @Override
    public void init() {
        reviewDAO = new ReviewDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (user = (User) (session != null ? session.getAttribute("loggedInUser") : null));
        
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        List<ProductReview> reviews = reviewDAO.getAllReviews();
        request.setAttribute("reviews", reviews);

        request.getRequestDispatcher("/WEB-INF/admin/reviews.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (user = (User) (session != null ? session.getAttribute("loggedInUser") : null));
        
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Admin role required");
            return;
        }

        String action = request.getParameter("action");
        String reviewIdStr = request.getParameter("reviewId");

        if (ValidationUtil.isEmpty(reviewIdStr) || !ValidationUtil.isValidInt(reviewIdStr)) {
            response.sendRedirect(request.getContextPath() + "/admin/reviews");
            return;
        }

        int reviewId = Integer.parseInt(reviewIdStr);

        try {
            if ("hide".equalsIgnoreCase(action)) {
                if (reviewDAO.setReviewActiveStatus(reviewId, false)) {
                    session.setAttribute("reviewMsg", "Review hidden successfully!");
                } else {
                    session.setAttribute("reviewError", "Failed to hide review.");
                }
            } else if ("restore".equalsIgnoreCase(action)) {
                if (reviewDAO.setReviewActiveStatus(reviewId, true)) {
                    session.setAttribute("reviewMsg", "Review restored successfully!");
                } else {
                    session.setAttribute("reviewError", "Failed to restore review.");
                }
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
                return;
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/reviews");
    }
}
