package com.hidrip.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.util.logging.Logger;

import com.hidrip.dao.OrderDAO;
import com.hidrip.dao.impl.OrderDAOImpl;
import com.hidrip.model.Order;
import com.hidrip.model.User;
import com.hidrip.util.InvoicePDFGenerator;
import com.hidrip.util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/download-invoice")
public class DownloadInvoiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(DownloadInvoiceServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        // 1. Verify User Login
        if (session == null || session.getAttribute("loggedInUser") == null) {
            logger.warning("[DownloadInvoiceServlet] Unauthenticated user attempted to download invoice.");
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        // 2. Validate Order ID Parameter
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            logger.warning("[DownloadInvoiceServlet] Download request received without order ID.");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing Order ID.");
            return;
        }

        int orderId;
        try {
            orderId = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            logger.warning("[DownloadInvoiceServlet] Invalid order ID format: " + idParam);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Order ID.");
            return;
        }

        OrderDAO orderDAO = new OrderDAOImpl();
        Order order = orderDAO.getOrderById(orderId);

        if (order == null) {
            logger.warning("[DownloadInvoiceServlet] Order not found for ID: " + orderId);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found.");
            return;
        }

        // 3. Security Check: Validate Order Ownership or Admin Role
        boolean isOwner = (order.getUserId() == user.getUserId());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());

        if (!isOwner && !isAdmin) {
            logger.warning("[DownloadInvoiceServlet] Access Denied: User " + user.getUserId() + " attempted to access Order " + orderId);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You do not have permission to download this invoice.");
            return;
        }

        // 4. Generate Tracking URL dynamically
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();
        String trackingUrl = scheme + "://" + serverName + ":" + serverPort + contextPath + "/track-order?id=" + orderId;

        // 5. Generate and stream PDF invoice
        byte[] pdfBytes = InvoicePDFGenerator.generateInvoicePDF(orderId, trackingUrl);
        if (pdfBytes == null) {
            logger.severe("[DownloadInvoiceServlet] Invoice PDF generation failed for order: " + orderId);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to generate invoice PDF.");
            return;
        }

        response.setContentType("application/pdf");
        response.setContentLength(pdfBytes.length);
        response.setHeader("Content-Disposition", "attachment; filename=invoice_" + orderId + ".pdf");

        try (OutputStream os = response.getOutputStream()) {
            os.write(pdfBytes);
            os.flush();
            logger.info("[DownloadInvoiceServlet] Successfully served invoice PDF for order ID: " + orderId + " to user: " + user.getUserId());
        } catch (Exception e) {
            logger.severe("[DownloadInvoiceServlet] Error streaming PDF output: " + e.getMessage());
        }
    }
}
