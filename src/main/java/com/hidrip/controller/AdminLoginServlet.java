package com.hidrip.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.hidrip.model.User;
import com.hidrip.util.LoggerUtil;

/**
 * AdminLoginServlet
 *
 * Serves only the admin login UI at GET /admin/login.
 * Authentication logic remains entirely in LoginServlet (POST /login).
 * This servlet does NOT duplicate any authentication code.
 */
@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final java.util.logging.Logger logger =
            LoggerUtil.getLogger(AdminLoginServlet.class);

    // =========================================
    // GET /admin/login — Serve the admin login page
    // =========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // If already logged in as ADMIN, redirect straight to dashboard
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("loggedInUser");
            if (user != null && "ADMIN".equalsIgnoreCase(user.getRole())) {
                logger.info("Admin already logged in, redirecting to dashboard: " + user.getEmail());
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }
        }

        request.getRequestDispatcher("/WEB-INF/admin/login.jsp")
               .forward(request, response);
    }
}
