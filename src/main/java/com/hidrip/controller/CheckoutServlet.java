package com.hidrip.controller;

import java.io.IOException;

import java.util.List;

import com.hidrip.dao.CartDAO;
import com.hidrip.dao.OrderDAO;

import com.hidrip.dao.impl.CartDAOImpl;
import com.hidrip.dao.impl.OrderDAOImpl;

import com.hidrip.model.CartItem;
import com.hidrip.model.Order;
import com.hidrip.model.OrderItem;
import com.hidrip.model.User;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpSession;



@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;



    // =========================================
    // LOAD CHECKOUT PAGE
    // =========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);



        // =========================================
        // CHECK LOGIN
        // =========================================

        if(session == null ||
           session.getAttribute("loggedInUser") == null){

            response.sendRedirect(
                    request.getContextPath()
                    + "/login");

            return;
        }



        User user =
                (User) session.getAttribute(
                        "loggedInUser");



        CartDAO cartDAO =
                new CartDAOImpl();



        // =========================================
        // GET CART
        // =========================================

        int cartId =
                cartDAO.getCartIdByUserId(
                        user.getUserId());



        List<CartItem> cartItems =
                cartDAO.getCartItems(
                        cartId);



        double total = cartDAO.getCartTotal(cartId);

        // Re-validate and recalculate session coupon discount for doGet
        double discountVal = 0.0;
        com.hidrip.model.Coupon appliedCoupon = (com.hidrip.model.Coupon) session.getAttribute("appliedCoupon");
        if (appliedCoupon != null) {
            com.hidrip.dao.CouponDAO couponDAO = new com.hidrip.dao.impl.CouponDAOImpl();
            String errorMsg = couponDAO.validateCoupon(appliedCoupon.getCouponCode(), total);
            if (errorMsg != null) {
                session.removeAttribute("appliedCoupon");
                session.removeAttribute("couponDiscount");
                session.removeAttribute("couponSuccessMessage");
                session.setAttribute("couponError", "Coupon removed: " + errorMsg);
            } else {
                discountVal = couponDAO.calculateDiscount(appliedCoupon, total);
                session.setAttribute("couponDiscount", discountVal);
            }
        }

        // =========================================
        // SEND TO JSP
        // =========================================
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", total);

        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }



    // =========================================
    // PLACE ORDER
    // =========================================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);



        // =========================================
        // CHECK LOGIN
        // =========================================

        if(session == null ||
           session.getAttribute("loggedInUser") == null){

            response.sendRedirect(
                    request.getContextPath()
                    + "/login");

            return;
        }



        User user =
                (User) session.getAttribute(
                        "loggedInUser");



        // =========================================
        // FORM DATA
        // =========================================

        String address = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("address"));
        String paymentMethod = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("paymentMethod"));

        java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(CheckoutServlet.class);

        if (com.hidrip.util.ValidationUtil.isEmpty(address) || com.hidrip.util.ValidationUtil.isEmpty(paymentMethod)) {
            // Usually we'd forward with error message, but the checkout form just needs simple validation for now
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }



        CartDAO cartDAO =
                new CartDAOImpl();

        OrderDAO orderDAO =
                new OrderDAOImpl();



        // =========================================
        // GET CART
        // =========================================

        int cartId =
                cartDAO.getCartIdByUserId(
                        user.getUserId());



        List<CartItem> cartItems =
                cartDAO.getCartItems(
                        cartId);



        double total = cartDAO.getCartTotal(cartId);
        double deliveryFee = com.hidrip.util.PricingUtil.calculateDeliveryFee(total);
        double discount = 0.0;

        com.hidrip.model.Coupon appliedCoupon = (com.hidrip.model.Coupon) session.getAttribute("appliedCoupon");
        if (appliedCoupon != null) {
            com.hidrip.dao.CouponDAO couponDAO = new com.hidrip.dao.impl.CouponDAOImpl();
            String errorMsg = couponDAO.validateCoupon(appliedCoupon.getCouponCode(), total);
            if (errorMsg == null) {
                discount = couponDAO.calculateDiscount(appliedCoupon, total);
                couponDAO.incrementUsage(appliedCoupon.getCouponCode());
            }
            session.removeAttribute("appliedCoupon");
            session.removeAttribute("couponDiscount");
            session.removeAttribute("couponSuccessMessage");
            session.removeAttribute("couponError");
        }
        double finalTotal = com.hidrip.util.PricingUtil.calculateFinalAmount(total, deliveryFee, discount);

        // =========================================
        // SIGNATURE VERIFICATION & REPLAY PROTECTION
        // =========================================
        String gatewayVal = "COD";
        String paymentStatusVal = "PENDING";
        String rzpOrderId = null;
        String rzpPaymentId = null;
        String rzpSignature = null;
        java.sql.Timestamp transactionTime = null;

        if ("RAZORPAY".equalsIgnoreCase(paymentMethod)) {
            rzpOrderId = request.getParameter("razorpayOrderId");
            rzpPaymentId = request.getParameter("razorpayPaymentId");
            rzpSignature = request.getParameter("razorpaySignature");

            if (com.hidrip.util.ValidationUtil.isEmpty(rzpOrderId) ||
                com.hidrip.util.ValidationUtil.isEmpty(rzpPaymentId) ||
                com.hidrip.util.ValidationUtil.isEmpty(rzpSignature)) {
                logger.severe("Razorpay payment details are missing.");
                response.sendRedirect(request.getContextPath() + "/checkout?error=Payment+details+missing");
                return;
            }

            // 1. Signature Verification
            boolean verified = com.hidrip.util.PaymentService.verifySignature(rzpOrderId, rzpPaymentId, rzpSignature);
            if (!verified) {
                logger.severe("Razorpay signature verification failed!");
                response.sendRedirect(request.getContextPath() + "/checkout?error=Payment+verification+failed");
                return;
            }

            // 2. Duplicate Refresh / Replay Protection
            if (orderDAO.isPaymentIdProcessed(rzpPaymentId)) {
                logger.warning("Duplicate order submission detected for payment ID: " + rzpPaymentId);
                response.sendRedirect(request.getContextPath() + "/checkout?error=Duplicate+payment+submission");
                return;
            }

            gatewayVal = "RAZORPAY";
            paymentStatusVal = "SUCCESS";
            transactionTime = new java.sql.Timestamp(System.currentTimeMillis());
        }

        // =========================================
        // PLACE ORDER WITH ITEMS (TRANSACTIONAL)
        // =========================================
        Order order = new Order();
        order.setUserId(user.getUserId());
        order.setTotalAmount(finalTotal);
        order.setPaymentMethod(paymentMethod);
        order.setOrderStatus("PLACED");
        order.setDeliveryAddress(address);
        order.setSubtotal(total);
        order.setCouponCode(appliedCoupon != null ? appliedCoupon.getCouponCode() : null);
        order.setCouponDiscount(discount);
        order.setDeliveryFee(deliveryFee);
        order.setFinalAmount(finalTotal);
        order.setPaymentGateway(gatewayVal);
        order.setPaymentStatus(paymentStatusVal);
        order.setRazorpayOrderId(rzpOrderId);
        order.setRazorpayPaymentId(rzpPaymentId);
        order.setRazorpaySignature(rzpSignature);
        order.setTransactionTime(transactionTime);

        List<OrderItem> orderItems = new java.util.ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem item = new OrderItem();
            item.setProductId(cartItem.getProductId());
            item.setQuantity(cartItem.getQuantity());
            item.setUnitPrice(cartItem.getUnitPrice());
            item.setSizeLabel(cartItem.getSizeLabel());
            orderItems.add(item);
        }

        int orderId = 0;
        try {
            orderId = orderDAO.placeOrderWithItems(order, orderItems);
        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Checkout failed due to transactional error", e);
            if ("INSUFFICIENT_STOCK".equals(e.getMessage())) {
                response.sendRedirect(request.getContextPath() + "/checkout?error=Some+items+in+your+cart+are+out+of+stock.+Please+update+your+cart.");
            } else {
                response.sendRedirect(request.getContextPath() + "/checkout?error=Order+placement+failed.+Please+try+again.");
            }
            return;
        }

        if (orderId > 0) {
            logger.info("[CheckoutServlet] Generated Order ID: " + orderId);
            com.hidrip.dao.TrackingDAO trackingDAO = new com.hidrip.dao.impl.TrackingDAOImpl();
            String courier = trackingDAO.assignRandomCourier();
            String trackingNum = trackingDAO.generateTrackingNumber(orderId);
            java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
            java.sql.Date estDate = trackingDAO.calculateEstimatedDeliveryDate(now, "PLACED");
            
            boolean updated = trackingDAO.updateOrderTrackingDetails(orderId, trackingNum, courier, estDate);
            logger.info("[CheckoutServlet] updateOrderTrackingDetails for Order ID " + orderId + " returned: " + updated);
            
            boolean inserted = trackingDAO.addTrackingEvent(orderId, "PLACED", "Bengaluru", "Order received successfully");
            logger.info("[CheckoutServlet] addTrackingEvent for Order ID " + orderId + " returned: " + inserted);
        }



        // =========================================
        // CLEAR CART
        // =========================================

        cartDAO.clearCart(
                cartId);

        // =========================================
        // GENERATE PDF INVOICE AND SEND CONFIRMATION EMAIL
        // =========================================
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();
        String trackingUrl = scheme + "://" + serverName + ":" + serverPort + contextPath + "/track-order?id=" + orderId;

        final byte[] pdfBytes = com.hidrip.util.InvoicePDFGenerator.generateInvoicePDF(orderId, trackingUrl);
        final String userEmail = user.getEmail();
        final String userFullName = user.getFullName();
        final int finalOrderId = orderId;

        new Thread(() -> {
            try {
                com.hidrip.util.EmailService.sendOrderConfirmation(userEmail, userFullName, finalOrderId, pdfBytes);
                com.hidrip.util.EmailService.sendPaymentSuccessful(userEmail, userFullName, finalOrderId);
            } catch (Exception e) {
                logger.log(java.util.logging.Level.SEVERE, "Failed to send async order confirmation email", e);
            }
        }).start();

        // =========================================
        // REDIRECT
        // =========================================

        logger.info("Order placed successfully. Order ID: " + orderId + " by User ID: " + user.getUserId());
        response.sendRedirect(
                request.getContextPath()
                + "/order-success");
    }

}
