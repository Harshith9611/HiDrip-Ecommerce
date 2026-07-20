package com.hidrip.controller;

import java.io.IOException;
import java.sql.Date;
import java.util.List;
import com.hidrip.dao.CouponDAO;
import com.hidrip.dao.impl.CouponDAOImpl;
import com.hidrip.model.Coupon;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/coupons")
public class AdminCouponServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CouponDAO couponDAO = new CouponDAOImpl();
        List<Coupon> coupons = couponDAO.getAllCoupons();
        request.setAttribute("coupons", coupons);
        request.getRequestDispatcher("/WEB-INF/admin/admin-coupons.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CouponDAO couponDAO = new CouponDAOImpl();
        String action = request.getParameter("action");

        try {
            if ("add".equalsIgnoreCase(action)) {
                Coupon coupon = new Coupon();
                coupon.setCouponCode(request.getParameter("couponCode").trim().toUpperCase());
                coupon.setCouponName(request.getParameter("couponName"));
                coupon.setDescription(request.getParameter("description"));
                coupon.setDiscountType(request.getParameter("discountType"));
                coupon.setDiscountValue(Double.parseDouble(request.getParameter("discountValue")));
                coupon.setMinimumOrderAmount(Double.parseDouble(request.getParameter("minimumOrderAmount")));
                
                String maxDiscStr = request.getParameter("maximumDiscount");
                coupon.setMaximumDiscount((maxDiscStr == null || maxDiscStr.trim().isEmpty()) ? null : Double.parseDouble(maxDiscStr));
                
                String startStr = request.getParameter("startDate");
                coupon.setStartDate((startStr == null || startStr.trim().isEmpty()) ? null : Date.valueOf(startStr));
                
                String expiryStr = request.getParameter("expiryDate");
                coupon.setExpiryDate((expiryStr == null || expiryStr.trim().isEmpty()) ? null : Date.valueOf(expiryStr));
                
                String limitStr = request.getParameter("usageLimit");
                coupon.setUsageLimit((limitStr == null || limitStr.trim().isEmpty()) ? null : Integer.parseInt(limitStr));
                
                coupon.setIsActive(1);
                couponDAO.createCoupon(coupon);

            } else if ("update".equalsIgnoreCase(action)) {
                Coupon coupon = new Coupon();
                coupon.setCouponId(Integer.parseInt(request.getParameter("couponId")));
                coupon.setCouponCode(request.getParameter("couponCode").trim().toUpperCase());
                coupon.setCouponName(request.getParameter("couponName"));
                coupon.setDescription(request.getParameter("description"));
                coupon.setDiscountType(request.getParameter("discountType"));
                coupon.setDiscountValue(Double.parseDouble(request.getParameter("discountValue")));
                coupon.setMinimumOrderAmount(Double.parseDouble(request.getParameter("minimumOrderAmount")));
                
                String maxDiscStr = request.getParameter("maximumDiscount");
                coupon.setMaximumDiscount((maxDiscStr == null || maxDiscStr.trim().isEmpty()) ? null : Double.parseDouble(maxDiscStr));
                
                String startStr = request.getParameter("startDate");
                coupon.setStartDate((startStr == null || startStr.trim().isEmpty()) ? null : Date.valueOf(startStr));
                
                String expiryStr = request.getParameter("expiryDate");
                coupon.setExpiryDate((expiryStr == null || expiryStr.trim().isEmpty()) ? null : Date.valueOf(expiryStr));
                
                String limitStr = request.getParameter("usageLimit");
                coupon.setUsageLimit((limitStr == null || limitStr.trim().isEmpty()) ? null : Integer.parseInt(limitStr));
                
                coupon.setIsActive(Integer.parseInt(request.getParameter("isActive")));
                couponDAO.updateCoupon(coupon);

            } else if ("delete".equalsIgnoreCase(action)) {
                int couponId = Integer.parseInt(request.getParameter("couponId"));
                couponDAO.deleteCoupon(couponId);

            } else if ("toggle".equalsIgnoreCase(action)) {
                int couponId = Integer.parseInt(request.getParameter("couponId"));
                int active = Integer.parseInt(request.getParameter("isActive"));
                if (active == 1) {
                    couponDAO.activateCoupon(couponId);
                } else {
                    couponDAO.deactivateCoupon(couponId);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/coupons");
    }
}
