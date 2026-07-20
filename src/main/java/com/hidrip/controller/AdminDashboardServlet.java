package com.hidrip.controller;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

import com.hidrip.dao.AdminDAO;
import com.hidrip.dao.impl.AdminDAOImpl;
import com.hidrip.model.Order;
import com.hidrip.util.AdminAnalyticsHelper;
import com.hidrip.util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(AdminDashboardServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        AdminDAO adminDAO = new AdminDAOImpl();

        // 1. Fetch Executive Overview metrics
        int totalUsers = adminDAO.getTotalUsers();
        int totalProducts = adminDAO.getTotalProducts();
        int totalOrders = adminDAO.getTotalOrders();
        double totalRevenue = adminDAO.getTotalRevenue();
        List<Order> recentOrders = adminDAO.getRecentOrders();

        int todayOrders = AdminAnalyticsHelper.getTodayOrdersCount();
        double todayRevenue = AdminAnalyticsHelper.getTodayRevenue();
        int pendingOrders = AdminAnalyticsHelper.getPendingOrdersCount();
        int deliveredOrders = AdminAnalyticsHelper.getDeliveredOrdersCount();
        double aov = AdminAnalyticsHelper.getAverageOrderValue();

        List<AdminAnalyticsHelper.LowStockProduct> lowStockProducts = AdminAnalyticsHelper.getLowStockProducts();

        // Check for AJAX Live Updates parameter
        if ("true".equals(request.getParameter("ajax"))) {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            String json = String.format(
                "{\"totalUsers\":%d,\"totalProducts\":%d,\"totalOrders\":%d,\"totalRevenue\":%.2f," +
                "\"todayOrders\":%d,\"todayRevenue\":%.2f,\"pendingOrders\":%d,\"deliveredOrders\":%d,\"aov\":%.2f}",
                totalUsers, totalProducts, totalOrders, totalRevenue,
                todayOrders, todayRevenue, pendingOrders, deliveredOrders, aov
            );
            response.getWriter().write(json);
            return;
        }

        // Fetch Notifications and Timeline
        List<AdminAnalyticsHelper.AdminNotification> notifications = AdminAnalyticsHelper.getNotifications();
        List<AdminAnalyticsHelper.AdminActivity> activityTimeline = AdminAnalyticsHelper.getActivityTimeline();

        // 2. Bind to request attributes
        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("totalOrders", totalOrders);
        request.setAttribute("totalRevenue", totalRevenue);
        request.setAttribute("recentOrders", recentOrders);

        request.setAttribute("todayOrders", todayOrders);
        request.setAttribute("todayRevenue", todayRevenue);
        request.setAttribute("pendingOrders", pendingOrders);
        request.setAttribute("deliveredOrders", deliveredOrders);
        request.setAttribute("aov", aov);
        request.setAttribute("lowStockProducts", lowStockProducts);
        request.setAttribute("notifications", notifications);
        request.setAttribute("activityTimeline", activityTimeline);

        logger.info("[AdminDashboardServlet] Loaded Executive Overview metrics, notifications, and timeline logs.");

        request.getRequestDispatcher("/WEB-INF/admin/dashboard.jsp").forward(request, response);
    }
}
