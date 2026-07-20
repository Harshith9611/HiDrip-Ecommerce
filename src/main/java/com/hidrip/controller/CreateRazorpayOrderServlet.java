package com.hidrip.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.hidrip.dao.CartDAO;
import com.hidrip.dao.impl.CartDAOImpl;
import com.hidrip.model.User;
import com.hidrip.util.LoggerUtil;
import com.hidrip.util.PaymentService;
import com.hidrip.util.PricingUtil;

@WebServlet("/create-razorpay-order")
public class CreateRazorpayOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(CreateRazorpayOrderServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        org.json.JSONObject jsonResponse = new org.json.JSONObject();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            jsonResponse.put("error", "Unauthorized. Please log in.");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(jsonResponse.toString());
            return;
        }

        try {
            User user = (User) session.getAttribute("loggedInUser");
            CartDAO cartDAO = new CartDAOImpl();
            int cartId = cartDAO.getCartIdByUserId(user.getUserId());
            double total = cartDAO.getCartTotal(cartId);
            double deliveryFee = PricingUtil.calculateDeliveryFee(total);
            double discount = 0.0;

            com.hidrip.model.Coupon appliedCoupon = (com.hidrip.model.Coupon) session.getAttribute("appliedCoupon");
            if (appliedCoupon != null) {
                com.hidrip.dao.CouponDAO couponDAO = new com.hidrip.dao.impl.CouponDAOImpl();
                String errorMsg = couponDAO.validateCoupon(appliedCoupon.getCouponCode(), total);
                if (errorMsg == null) {
                    discount = couponDAO.calculateDiscount(appliedCoupon, total);
                }
            }
            double finalTotal = PricingUtil.calculateFinalAmount(total, deliveryFee, discount);

            logger.info("Creating Razorpay order for amount: " + finalTotal + " (User: " + user.getEmail() + ")");
            String razorpayOrderId = PaymentService.createRazorpayOrder(finalTotal);

            if (razorpayOrderId != null) {
                jsonResponse.put("success", true);
                jsonResponse.put("orderId", razorpayOrderId);
                jsonResponse.put("keyId", PaymentService.getRazorpayKeyId());
                jsonResponse.put("amount", Math.round(finalTotal * 100.0)); // in paise
                jsonResponse.put("customerName", user.getFullName());
                jsonResponse.put("customerEmail", user.getEmail());
                jsonResponse.put("customerPhone", user.getPhone() != null ? user.getPhone() : "");
                response.getWriter().write(jsonResponse.toString());
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("error", "Failed to create payment order: returned null ID");
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write(jsonResponse.toString());
            }
        } catch (Throwable e) {
            logger.log(Level.SEVERE, "Razorpay Order Creation Failed", e);
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e); // Print full stack trace to standard error
            jsonResponse.put("success", false);
            jsonResponse.put("error", e.getMessage() != null ? e.getMessage() : e.toString());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(jsonResponse.toString());
        }
    }
}
