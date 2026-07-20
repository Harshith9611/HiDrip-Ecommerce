package com.hidrip.controller;

import java.io.IOException;

import com.hidrip.dao.CartDAO;
import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.impl.CartDAOImpl;
import com.hidrip.dao.impl.ProductDAOImpl;
import com.hidrip.model.Product;
import com.hidrip.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-to-cart")
public class AddToCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartDAO cartDAO;
    private ProductDAO productDAO;

    @Override
    public void init() {

        cartDAO = new CartDAOImpl();
        productDAO = new ProductDAOImpl();
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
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

            // =========================================
            // PRODUCT ID
            // =========================================

            int productId =
                    Integer.parseInt(
                    request.getParameter(
                            "productId"));

            // =========================================
            // GET PRODUCT
            // =========================================

            Product product =
                    productDAO.getProductById(
                            productId);

            if(product == null){

                response.sendRedirect(
                        request.getContextPath()
                        + "/products");

                return;
            }

            // =========================================
            // GET CART ID
            // =========================================

            int cartId =
                    cartDAO.getCartIdByUserId(
                            user.getUserId());

            // =========================================
            // CREATE CART
            // =========================================

            if(cartId == 0){

                cartId =
                        cartDAO.createCart(
                                user.getUserId());
            }

            // =========================================
            // ADD TO DATABASE CART
            // =========================================

            String sizeLabel = request.getParameter("size");
            if (sizeLabel == null || sizeLabel.trim().isEmpty()) {
                java.util.List<com.hidrip.model.ProductSize> pSizes = productDAO.getSizesByProductId(productId);
                if (pSizes != null && !pSizes.isEmpty()) {
                    sizeLabel = pSizes.get(0).getSizeLabel();
                } else {
                    sizeLabel = "Standard";
                }
            }

            cartDAO.addToCart(
                    cartId,
                    productId,
                    1,
                    product.getPrice(),
                    sizeLabel);

            // =========================================
            // REDIRECT
            // =========================================

            response.sendRedirect(
                    request.getContextPath()
                    + "/cart");

        }

        catch(Exception e){

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);

            response.sendRedirect(
                    request.getContextPath()
                    + "/products");
        }
    }
}
