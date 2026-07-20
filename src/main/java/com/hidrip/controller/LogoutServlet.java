package com.hidrip.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpSession;

@WebServlet(urlPatterns = {"/logout", "/admin/logout"})
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        boolean isAdmin = false;

        if (session != null) {
            com.hidrip.model.User user = (com.hidrip.model.User) session.getAttribute("loggedInUser");
            if (user != null && "ADMIN".equalsIgnoreCase(user.getRole())) {
                isAdmin = true;
            }
            session.invalidate();
        }

        if (isAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

}
