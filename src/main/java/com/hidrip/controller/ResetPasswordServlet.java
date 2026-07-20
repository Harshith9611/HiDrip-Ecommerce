package com.hidrip.controller;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.logging.Logger;
import com.hidrip.dao.PasswordResetDAO;
import com.hidrip.dao.UserDAO;
import com.hidrip.dao.impl.PasswordResetDAOImpl;
import com.hidrip.dao.impl.UserDAOImpl;
import com.hidrip.model.PasswordResetToken;
import com.hidrip.util.LoggerUtil;
import com.hidrip.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(ResetPasswordServlet.class);

    private final UserDAO userDAO = new UserDAOImpl();
    private final PasswordResetDAO resetDAO = new PasswordResetDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String tokenStr = request.getParameter("token");
        if (ValidationUtil.isEmpty(tokenStr)) {
            request.setAttribute("errorMessage", "Invalid reset token.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        PasswordResetToken token = resetDAO.getResetToken(tokenStr);
        if (token == null || token.isUsed() || token.getExpiryTime().before(new Timestamp(System.currentTimeMillis()))) {
            request.setAttribute("errorMessage", "The reset link is invalid or has expired.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        request.setAttribute("token", tokenStr);
        request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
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
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        String tokenStr = request.getParameter("token");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (ValidationUtil.isEmpty(tokenStr)) {
            request.setAttribute("errorMessage", "Invalid reset token.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        PasswordResetToken token = resetDAO.getResetToken(tokenStr);
        if (token == null || token.isUsed() || token.getExpiryTime().before(new Timestamp(System.currentTimeMillis()))) {
            request.setAttribute("errorMessage", "The reset link is invalid or has expired.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.isStrongPassword(password)) {
            request.setAttribute("token", tokenStr);
            request.setAttribute("errorMessage", "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, and one digit.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("token", tokenStr);
            request.setAttribute("errorMessage", "Passwords do not match.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        // Hash using BCrypt
        String hashedPwd = org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());

        // Update password and mark token as used
        boolean pwdUpdated = userDAO.updatePassword(token.getUserId(), hashedPwd);
        boolean tokenUsed = resetDAO.markTokenAsUsed(tokenStr);

        if (pwdUpdated && tokenUsed) {
            request.setAttribute("successMessage", "Password Updated Successfully");
            request.setAttribute("resetSuccess", true);
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
        } else {
            request.setAttribute("token", tokenStr);
            request.setAttribute("errorMessage", "An error occurred while resetting the password. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
        }
    }
}
