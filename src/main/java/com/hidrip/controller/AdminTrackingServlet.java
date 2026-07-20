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

@WebServlet("/admin/order-tracking")
public class AdminTrackingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            request.getRequestDispatcher("/WEB-INF/admin/access-denied.jsp").forward(request, response);
            return;
        }

        String orderIdStr = request.getParameter("orderId");
        if (orderIdStr == null || orderIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing Order ID");
            return;
        }

        int orderId = Integer.parseInt(orderIdStr);
        OrderDAO orderDAO = new OrderDAOImpl();
        Order order = orderDAO.getOrderById(orderId);

        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
            return;
        }

        TrackingDAO trackingDAO = new TrackingDAOImpl();
        List<TrackingEvent> trackingHistory = trackingDAO.getTrackingHistory(orderId);

        request.setAttribute("order", order);
        request.setAttribute("trackingHistory", trackingHistory);
        request.getRequestDispatcher("/WEB-INF/admin/admin-order-tracking.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
            return;
        }

        // Validate CSRF
        String sessionCsrf = (String) session.getAttribute("csrfToken");
        String paramCsrf = request.getParameter("csrfToken");
        if (sessionCsrf == null || !sessionCsrf.equals(paramCsrf)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF check failed");
            return;
        }

        int orderId = Integer.parseInt(request.getParameter("orderId"));
        String newStatus = request.getParameter("status");
        String courier = request.getParameter("courier");
        String warehouse = request.getParameter("warehouse");
        String location = request.getParameter("location");
        String remarks = request.getParameter("remarks");

        OrderDAO orderDAO = new OrderDAOImpl();
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
            return;
        }

        String currentStatus = order.getOrderStatus();
        String normCurrent = currentStatus == null ? "" : currentStatus.replace(" ", "_").toUpperCase();
        String normNew = newStatus == null ? "" : newStatus.replace(" ", "_").toUpperCase();
        boolean validTransition = false;

        if ("PLACED".equals(normCurrent)) {
            validTransition = "CONFIRMED".equals(normNew) || "CANCELLED".equals(normNew);
        } else if ("CONFIRMED".equals(normCurrent)) {
            validTransition = "PACKED".equals(normNew) || "CANCELLED".equals(normNew);
        } else if ("PACKED".equals(normCurrent)) {
            validTransition = "SHIPPED".equals(normNew);
        } else if ("SHIPPED".equals(normCurrent)) {
            validTransition = "OUT_FOR_DELIVERY".equals(normNew);
        } else if ("OUT_FOR_DELIVERY".equals(normCurrent)) {
            validTransition = "DELIVERED".equals(normNew);
        }

        if (validTransition) {
            TrackingDAO trackingDAO = new TrackingDAOImpl();

            // Set up default values for location & remarks if left blank
            if (location == null || location.trim().isEmpty()) {
                if ("CONFIRMED".equals(normNew)) {
                    location = "Bangalore Fulfillment Center";
                } else if ("PACKED".equals(normNew)) {
                    location = "Bangalore Warehouse";
                } else if ("SHIPPED".equals(normNew)) {
                    location = "Bengaluru Port";
                } else if ("OUT_FOR_DELIVERY".equals(normNew)) {
                    location = "Local sorting facility";
                } else if ("DELIVERED".equals(normNew)) {
                    location = "Customer Doorstep";
                } else if ("CANCELLED".equals(normNew)) {
                    location = "Fulfillment Hub";
                } else {
                    location = "Main Fulfillment Center";
                }
            }

            if (remarks == null || remarks.trim().isEmpty()) {
                if ("CONFIRMED".equals(normNew)) {
                    remarks = "Order confirmed and processed.";
                } else if ("PACKED".equals(normNew)) {
                    remarks = "Your items have been packed and are ready for shipment.";
                } else if ("SHIPPED".equals(normNew)) {
                    remarks = "Your package has been handed over to the courier partner.";
                } else if ("OUT_FOR_DELIVERY".equals(normNew)) {
                    remarks = "Your package is out for delivery today.";
                } else if ("DELIVERED".equals(normNew)) {
                    remarks = "Package delivered successfully.";
                } else if ("CANCELLED".equals(normNew)) {
                    remarks = "Order cancelled.";
                } else {
                    remarks = "Order status updated.";
                }
            }

            // Determine tracking details to update on orders table
            String tNum = order.getTrackingNumber();
            if (tNum == null || tNum.isEmpty()) {
                tNum = trackingDAO.generateTrackingNumber(orderId);
            }

            String cPart = courier;
            if (cPart == null || cPart.trim().isEmpty()) {
                cPart = order.getCourierPartner();
                if (cPart == null || cPart.isEmpty()) {
                    cPart = trackingDAO.assignRandomCourier();
                }
            }

            String wHouse = warehouse;
            if (wHouse == null || wHouse.trim().isEmpty()) {
                wHouse = order.getWarehouse();
                if (wHouse == null || wHouse.isEmpty()) {
                    wHouse = "Bangalore Fulfillment Center";
                }
            }

            java.sql.Date newEstDate = trackingDAO.calculateEstimatedDeliveryDate(order.getOrderDate(), newStatus);
            if (newEstDate == null) {
                newEstDate = order.getEstimatedDeliveryDate();
            }

            // Update orders and tracking event
            orderDAO.updateOrderStatus(orderId, newStatus);
            trackingDAO.updateOrderTrackingDetails(orderId, tNum, cPart, newEstDate, wHouse);
            trackingDAO.addTrackingEvent(orderId, newStatus, location, remarks);

            session.setAttribute("trackingSuccess", "Order status transitioned to " + newStatus + " successfully!");
        } else {
            session.setAttribute("trackingError", "Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        response.sendRedirect(request.getContextPath() + "/admin/order-tracking?orderId=" + orderId);
    }
}
