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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;



    // =========================
    // LOAD REGISTER PAGE
    // =========================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/register.jsp")
                .forward(request, response);
    }



    // =========================
    // HANDLE REGISTER
    // =========================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // =========================
        // GET FORM DATA
        // =========================

        String fullName =
                com.hidrip.util.ValidationUtil.sanitize(request.getParameter("fullName"));

        String email =
                com.hidrip.util.ValidationUtil.sanitize(request.getParameter("email"));

        String phone =
                com.hidrip.util.ValidationUtil.sanitize(request.getParameter("phone"));

        String password =
                request.getParameter("password");

        String gender =
                com.hidrip.util.ValidationUtil.sanitize(request.getParameter("gender"));

        String address =
                com.hidrip.util.ValidationUtil.sanitize(request.getParameter("address"));

        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        request.setAttribute("gender", gender);
        request.setAttribute("address", address);

        java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(RegisterServlet.class);

        if (!com.hidrip.util.ValidationUtil.isValidLength(fullName, 2, 100)) {
            request.setAttribute("errorMessage", "Full name must be between 2 and 100 characters");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        if (!com.hidrip.util.ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        if (!com.hidrip.util.ValidationUtil.isStrongPassword(password)) {
            request.setAttribute("errorMessage", "Password must be at least 8 characters and contain uppercase, lowercase, and a digit");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        if (com.hidrip.util.ValidationUtil.isEmpty(phone) || com.hidrip.util.ValidationUtil.isEmpty(address) || com.hidrip.util.ValidationUtil.isEmpty(gender)) {
            request.setAttribute("errorMessage", "All fields are required");
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }



        // =========================
        // DAO OBJECT
        // =========================

        UserDAO userDAO =
                new UserDAOImpl();



        // =========================
        // EMAIL VALIDATION
        // =========================

        if(userDAO.emailExists(email)) {

            request.setAttribute(
                    "errorMessage",
                    "Email already registered");

            request.getRequestDispatcher(
                    "/WEB-INF/views/register.jsp")
                    .forward(request, response);

            return;
        }



        // =========================
        // PHONE VALIDATION
        // =========================

        if(userDAO.phoneExists(phone)) {

            request.setAttribute(
                    "errorMessage",
                    "Phone number already exists");

            request.getRequestDispatcher(
                    "/WEB-INF/views/register.jsp")
                    .forward(request, response);

            return;
        }



        // =========================
        // CREATE USER OBJECT
        // =========================

        User user = new User();

        user.setFullName(fullName);

        user.setEmail(email);

        user.setPhone(phone);

        user.setPassword(password);

        user.setGender(gender);

        user.setAddress(address);



        // =========================
        // REGISTER USER
        // =========================

        boolean status =
                userDAO.registerUser(user);



        // =========================
        // SUCCESS
        // =========================

        if(status) {
            logger.info("New user registered successfully: " + email);
            
            // Asynchronous email sending
            new Thread(() -> {
                try {
                    com.hidrip.util.EmailService.sendWelcomeEmail(user);
                    com.hidrip.util.EmailService.sendAdminRegistrationNotification(user);
                } catch (Exception e) {
                    logger.log(java.util.logging.Level.SEVERE, "Asynchronous registration email delivery failed", e);
                }
            }).start();

            response.sendRedirect(
                    request.getContextPath()
                    + "/login");
        }



        // =========================
        // FAILURE
        // =========================

        else {
            logger.warning("Registration failed for user: " + email);
            request.setAttribute(
                    "errorMessage",
                    "Registration failed");

            request.getRequestDispatcher(
                    "/WEB-INF/views/register.jsp")
                    .forward(request, response);
        }
    }

}
