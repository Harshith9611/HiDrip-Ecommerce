package com.hidrip.controller;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import com.hidrip.dao.PasswordResetDAO;
import com.hidrip.dao.UserDAO;
import com.hidrip.dao.impl.PasswordResetDAOImpl;
import com.hidrip.dao.impl.UserDAOImpl;
import com.hidrip.model.User;
import com.hidrip.util.LoggerUtil;
import com.hidrip.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(ForgotPasswordServlet.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    private final UserDAO userDAO = new UserDAOImpl();
    private final PasswordResetDAO resetDAO = new PasswordResetDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);

        // CSRF Token Validation
        String sessionCsrf = (String) session.getAttribute("csrfToken");
        String paramCsrf = request.getParameter("csrfToken");
        if (sessionCsrf == null || !sessionCsrf.equals(paramCsrf)) {
            request.setAttribute("errorMessage", "Security check failed. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
            return;
        }

        String email = ValidationUtil.sanitize(request.getParameter("email"));
        if (ValidationUtil.isEmpty(email) || !EMAIL_PATTERN.matcher(email).matches()) {
            request.setAttribute("errorMessage", "Please enter a valid email address.");
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
            return;
        }

        User user = userDAO.getUserByEmail(email);
        if (user != null) {
            // Rate Limiting check: max 3 requests in 30 minutes
            int requestCount = resetDAO.getRequestCountInLast30Mins(user.getUserId());
            if (requestCount >= 3) {
                logger.warning("Rate limit exceeded for forgot password request by user ID: " + user.getUserId());
                request.setAttribute("errorMessage", "Too many requests. Please try again after 30 minutes.");
                request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
                return;
            }

            // Invalidate all previous unused tokens for this user
            resetDAO.invalidatePreviousTokens(user.getUserId());

            // Generate secure random UUID token
            String token = UUID.randomUUID().toString();
            // Expire after 30 minutes
            Timestamp expiryTime = new Timestamp(System.currentTimeMillis() + (30 * 60 * 1000));

            boolean created = resetDAO.createResetToken(user.getUserId(), token, expiryTime);
            if (created) {
                // Graceful fallback: log to console/tomcat server output
                String scheme = request.getScheme();
                String serverName = request.getServerName();
                int serverPort = request.getServerPort();
                String contextPath = request.getContextPath();
                String resetUrl = scheme + "://" + serverName + ":" + serverPort + contextPath + "/reset-password?token=" + token;
                logger.info("Password reset email dispatched for user-id: " + user.getUserId());

                try {
                    // Send the production-grade email
                    com.hidrip.util.EmailService.sendResetEmail(email, user.getFullName(), resetUrl);
                } catch (Exception e) {
                    logger.log(java.util.logging.Level.SEVERE, "SMTP email transmission failed completely for user " + email, e);
                    request.setAttribute("errorMessage", "Failed to deliver the password reset email due to an SMTP error. Please contact administrator or try again later.");
                    request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
                    return;
                }
            } else {
                logger.severe("Failed to store password reset token for email: " + email);
                request.setAttribute("errorMessage", "An internal system error occurred. Please try again.");
                request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
                return;
            }
        }

        // Generic response to prevent email enumeration (Only shown if user doesn't exist OR email succeeded)
        request.setAttribute("successMessage", "If an account with that email exists, a password reset link has been sent.");
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }
}
