package com.hidrip.controller;

import java.io.IOException;

import com.hidrip.dao.UserDAO;

import com.hidrip.dao.impl.UserDAOImpl;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;



@WebServlet("/admin/delete-user")
public class DeleteUserServlet
extends HttpServlet {

    private static final long
    serialVersionUID = 1L;





    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)

            throws ServletException,
                   IOException {

        int userId =
                Integer.parseInt(
                request.getParameter(
                        "id"));



        UserDAO userDAO =
                new UserDAOImpl();



        userDAO.deleteUser(
                userId);




        response.sendRedirect(
                request.getContextPath()
                + "/admin/users");
    }

}
