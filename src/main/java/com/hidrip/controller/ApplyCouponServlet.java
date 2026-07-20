package com.hidrip.controller;

import java.io.IOException;
import com.hidrip.dao.CartDAO;
import com.hidrip.dao.CouponDAO;
import com.hidrip.dao.impl.CartDAOImpl;
import com.hidrip.dao.impl.CouponDAOImpl;
import com.hidrip.model.Coupon;
import com.hidrip.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/apply-coupon")
public class ApplyCouponServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        // Security check
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // CSRF Token Validation
        String sessionCsrf = (String) session.getAttribute("csrfToken");
        String paramCsrf = request.getParameter("csrfToken");
        if (sessionCsrf == null || !sessionCsrf.equals(paramCsrf)) {
            session.setAttribute("couponError", "Security check failed. Please try again.");
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        String couponCode = request.getParameter("couponCode");
        if (couponCode == null || couponCode.trim().isEmpty()) {
            session.setAttribute("couponError", "Promo code cannot be empty.");
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");
        CartDAO cartDAO = new CartDAOImpl();
        int cartId = cartDAO.getCartIdByUserId(user.getUserId());
        double total = cartDAO.getCartTotal(cartId);

        CouponDAO couponDAO = new CouponDAOImpl();
        String errorMsg = couponDAO.validateCoupon(couponCode, total);

        if (errorMsg != null) {
            session.setAttribute("couponError", errorMsg);
            session.removeAttribute("appliedCoupon");
            session.removeAttribute("couponDiscount");
            session.removeAttribute("couponSuccessMessage");
        } else {
            Coupon coupon = couponDAO.findByCode(couponCode.trim().toUpperCase());
            double discount = couponDAO.calculateDiscount(coupon, total);
            session.setAttribute("appliedCoupon", coupon);
            session.setAttribute("couponDiscount", discount);
            session.setAttribute("couponSuccessMessage", "Coupon '" + coupon.getCouponCode() + "' applied successfully!");
            session.removeAttribute("couponError");
        }

        response.sendRedirect(request.getContextPath() + "/checkout");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("appliedCoupon");
            session.removeAttribute("couponDiscount");
            session.removeAttribute("couponSuccessMessage");
            session.removeAttribute("couponError");
        }
        response.sendRedirect(request.getContextPath() + "/checkout");
    }
}
