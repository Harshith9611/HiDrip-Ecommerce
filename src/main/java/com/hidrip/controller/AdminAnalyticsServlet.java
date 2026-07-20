package com.hidrip.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import com.hidrip.dao.AdminDAO;
import com.hidrip.dao.impl.AdminDAOImpl;
import com.hidrip.util.AdminAnalyticsHelper;
import com.hidrip.util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/analytics")
public class AdminAnalyticsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(AdminAnalyticsServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        AdminDAO adminDAO = new AdminDAOImpl();

        // Core counts
        int totalUsers = adminDAO.getTotalUsers();
        double totalRevenue = adminDAO.getTotalRevenue();

        // Get filter inputs
        String range = request.getParameter("range");
        if (range == null) range = "thisyear";
        range = range.trim();

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        // Fetch analytical properties based on Date filters
        double[] monthlyRevenue = AdminAnalyticsHelper.getMonthlyRevenueArray(range, startDate, endDate);
        int[] monthlyOrders = AdminAnalyticsHelper.getMonthlyOrdersArray(range, startDate, endDate);
        int[] customerGrowth = AdminAnalyticsHelper.getCustomerGrowthArray(); // Growth is cumulative registered users
        Map<String, Integer> orderStatusCounts = AdminAnalyticsHelper.getOrderStatusCounts(range, startDate, endDate);
        List<AdminAnalyticsHelper.CategoryRevenue> revenueByCategory = AdminAnalyticsHelper.getRevenueByCategory(range, startDate, endDate);
        Map<String, Integer> paymentDistribution = AdminAnalyticsHelper.getPaymentMethodDistribution(range, startDate, endDate);
        List<AdminAnalyticsHelper.ProductSale> topSellingProducts = AdminAnalyticsHelper.getTopSellingProducts(range, startDate, endDate);
        List<AdminAnalyticsHelper.CustomerSpend> topCustomers = AdminAnalyticsHelper.getTopCustomers(range, startDate, endDate);
        List<AdminAnalyticsHelper.CouponUsageMetric> couponUsage = AdminAnalyticsHelper.getCouponUsageMetrics(range, startDate, endDate);

        // Bind attributes
        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("totalRevenue", totalRevenue);
        request.setAttribute("monthlyRevenue", monthlyRevenue);
        request.setAttribute("monthlyOrders", monthlyOrders);
        request.setAttribute("customerGrowth", customerGrowth);
        request.setAttribute("orderStatusCounts", orderStatusCounts);
        request.setAttribute("revenueByCategory", revenueByCategory);
        request.setAttribute("paymentDistribution", paymentDistribution);
        request.setAttribute("topSellingProducts", topSellingProducts);
        request.setAttribute("topCustomers", topCustomers);
        request.setAttribute("couponUsage", couponUsage);

        // Date selection persistence
        request.setAttribute("activeRange", range);
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);

        logger.info("[AdminAnalyticsServlet] Loaded BI analytical parameters with active filter: " + range);

        request.getRequestDispatcher("/WEB-INF/admin/analytics.jsp").forward(request, response);
    }
}
