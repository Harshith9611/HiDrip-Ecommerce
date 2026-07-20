package com.hidrip.controller;

import java.io.IOException;
import java.util.List;
import com.hidrip.dao.OrderDAO;
import com.hidrip.dao.TrackingDAO;
import com.hidrip.dao.impl.OrderDAOImpl;
import com.hidrip.dao.impl.TrackingDAOImpl;
import com.hidrip.model.Order;
import com.hidrip.model.TrackingEvent;
import com.hidrip.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/track-order")
public class TrackOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing Order ID");
            return;
        }

        int orderId = Integer.parseInt(idStr);
        OrderDAO orderDAO = new OrderDAOImpl();
        Order order = orderDAO.getOrderById(orderId);

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (order == null || (!"ADMIN".equals(loggedInUser.getRole()) && order.getUserId() != loggedInUser.getUserId())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
            return;
        }

        TrackingDAO trackingDAO = new TrackingDAOImpl();
        List<TrackingEvent> trackingHistory = trackingDAO.getTrackingHistory(orderId);

        request.setAttribute("order", order);
        request.setAttribute("trackingHistory", trackingHistory);
        request.setAttribute("trackingNumber", order.getTrackingNumber());
        request.setAttribute("courierPartner", order.getCourierPartner());
        request.setAttribute("estimatedDeliveryDate", order.getEstimatedDeliveryDate());
        request.setAttribute("currentStatus", order.getOrderStatus());
        request.setAttribute("warehouse", order.getWarehouse());
        request.getRequestDispatcher("/WEB-INF/views/track-order.jsp").forward(request, response);
    }
}
