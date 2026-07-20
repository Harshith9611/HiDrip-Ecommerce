package com.hidrip.controller;

import java.io.IOException;

import com.hidrip.dao.UserDAO;
import com.hidrip.dao.impl.UserDAOImpl;

import com.hidrip.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;



    // =========================
    // LOAD LOGIN PAGE
    // =========================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/login.jsp")
                .forward(request, response);
    }



    // =========================
    // HANDLE LOGIN
    // =========================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // =========================
        // GET FORM DATA
        // =========================

        String email =
                com.hidrip.util.ValidationUtil.sanitize(request.getParameter("email"));

        String password =
                request.getParameter("password");

        // Portal flag: "admin" means request originated from admin login page
        String portal =
                request.getParameter("portal");

        boolean isAdminPortal = "admin".equalsIgnoreCase(portal);

        request.setAttribute("email", email);

        java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(LoginServlet.class);

        // =========================
        // DETERMINE ERROR REDIRECT TARGET
        // =========================

        // If the login came from the admin portal, failed logins return to admin login page
        String errorView = isAdminPortal
                ? "/WEB-INF/admin/login.jsp"
                : "/WEB-INF/views/login.jsp";

        if (com.hidrip.util.ValidationUtil.isEmpty(email) || com.hidrip.util.ValidationUtil.isEmpty(password)) {
            request.setAttribute("errorMessage", "Email and password are required");
            request.getRequestDispatcher(errorView).forward(request, response);
            return;
        }

        if (!com.hidrip.util.ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format");
            request.getRequestDispatcher(errorView).forward(request, response);
            return;
        }



        // =========================
        // DAO OBJECT
        // =========================

        UserDAO userDAO =
                new UserDAOImpl();



        // =========================
        // LOGIN VALIDATION
        // =========================

        User user =
                userDAO.loginUser(
                        email,
                        password);



        // =========================
        // LOGIN SUCCESS
        // =========================

        if (user != null) {

            // -------------------------------------------------------
            // ADMIN PORTAL FLOW
            // -------------------------------------------------------
            if (isAdminPortal) {

                if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
                    // Authenticated user is not an admin — reject politely
                    logger.warning("Non-admin login attempt on admin portal: " + email);
                    request.setAttribute("errorMessage",
                            "Administrator access required. This portal is restricted to authorized administrators only.");
                    request.getRequestDispatcher("/WEB-INF/admin/login.jsp")
                           .forward(request, response);
                    return;
                }

                // Admin confirmed — invalidate pre-auth session, create fresh session (Session Fixation Fix)
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) { oldSession.invalidate(); }
                HttpSession session = request.getSession(true);
                session.setAttribute("loggedInUser", user);
                logger.info("Admin logged in successfully: user-id=" + user.getUserId());
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }

            // -------------------------------------------------------
            // CUSTOMER PORTAL FLOW
            // -------------------------------------------------------
            // Session Fixation Fix: invalidate old session before creating new one
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) { oldSession.invalidate(); }
            HttpSession session = request.getSession(true);

            session.setAttribute(
                    "loggedInUser",
                    user);

            logger.info("User logged in successfully: user-id=" + user.getUserId());
            response.sendRedirect(
                    request.getContextPath()
                    + "/home");

        }



        // =========================
        // LOGIN FAILED
        // =========================

        else {
            logger.warning("Failed login attempt for email: " + email);
            request.setAttribute(
                    "errorMessage",
                    "Invalid email or password");

            request.getRequestDispatcher(errorView)
                   .forward(request, response);
        }
    }

}
