package com.hidrip.controller;

import java.io.IOException;
import java.util.List;

import com.hidrip.dao.WishlistDAO;
import com.hidrip.dao.impl.WishlistDAOImpl;
import com.hidrip.model.Product;
import com.hidrip.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/wishlist")
public class WishlistServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private WishlistDAO wishlistDAO;

    @Override
    public void init() {

        wishlistDAO = new WishlistDAOImpl();
    }

    // =========================================
    // LOAD WISHLIST PAGE
    // =========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession();

        // =========================================
        // CHECK LOGIN
        // =========================================

        User user =
                (User) session.getAttribute(
                        "loggedInUser");

        if(user == null){

            response.sendRedirect(
                    request.getContextPath()
                    + "/login");

            return;
        }

        try {

            // Removed action handling from GET to enforce POST for state changes.

            // =========================================
            // LOAD WISHLIST
            // =========================================

            List<Product> wishlistProducts =
                    wishlistDAO.getWishlistByUser(
                            user.getUserId());

            request.setAttribute(
                    "wishlistProducts",
                    wishlistProducts);

            request.getRequestDispatcher(
                    "/WEB-INF/views/wishlist.jsp")
                    .forward(request, response);

        }

        catch(Exception e){
            java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(WishlistServlet.class);
            logger.log(java.util.logging.Level.SEVERE, "Error loading wishlist", e);

            response.sendRedirect(
                    request.getContextPath()
                    + "/products");
        }
    }

    // =========================================
    // ADD TO WISHLIST
    // =========================================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession();

        User user =
                (User) session.getAttribute(
                        "loggedInUser");

        // =========================================
        // CHECK LOGIN
        // =========================================

        if(user == null){

            response.sendRedirect(
                    request.getContextPath()
                    + "/login");

            return;
        }

        try {

            int productId = Integer.parseInt(request.getParameter("productId"));
            String action = request.getParameter("action");

            if(action != null && action.equals("remove")){
                wishlistDAO.removeFromWishlist(user.getUserId(), productId);
            } else {
                boolean exists = wishlistDAO.isInWishlist(user.getUserId(), productId);
                if(!exists){
                    wishlistDAO.addToWishlist(user.getUserId(), productId);
                }
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/wishlist");

        }

        catch(Exception e){
            java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(WishlistServlet.class);
            logger.log(java.util.logging.Level.SEVERE, "Error updating wishlist", e);

            response.sendRedirect(
                    request.getContextPath()
                    + "/products");
        }
    }
}
