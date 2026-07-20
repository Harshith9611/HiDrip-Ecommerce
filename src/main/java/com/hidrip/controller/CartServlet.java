package com.hidrip.controller;

import java.io.IOException;
import java.util.List;

import com.hidrip.dao.CartDAO;
import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.impl.CartDAOImpl;
import com.hidrip.dao.impl.ProductDAOImpl;
import com.hidrip.model.CartItem;
import com.hidrip.model.Product;
import com.hidrip.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;



@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final long
    serialVersionUID = 1L;



    // =========================================
    // LOAD CART PAGE
    // =========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);



        User user =
                (User) session.getAttribute(
                        "loggedInUser");



        CartDAO cartDAO =
                new CartDAOImpl();



        // =========================================
        // GET CART ID
        // =========================================

        int cartId =
                cartDAO.getCartIdByUserId(
                        user.getUserId());



        // =========================================
        // CREATE CART IF NOT EXISTS
        // =========================================

        if(cartId == 0){

            cartId =
            cartDAO.createCart(
                    user.getUserId());
        }



        // Removed action handling from GET to enforce POST for state changes.



        // =========================================
        // GET CART ITEMS
        // =========================================

        List<CartItem> cartItems =
                cartDAO.getCartItems(
                        cartId);



        // =========================================
        // TOTAL
        // =========================================

        double total =
                cartDAO.getCartTotal(
                        cartId);



        request.setAttribute(
                "cartItems",
                cartItems);

        request.setAttribute(
                "cartTotal",
                total);



        request.getRequestDispatcher(
                "/WEB-INF/views/cart.jsp")
                .forward(request, response);
    }



    // =========================================
    // ADD TO CART
    // =========================================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
    	HttpSession session =
    	        request.getSession();

    	if(session == null ||
    	   session.getAttribute(
    	   "loggedInUser") == null){

    	    response.sendRedirect(
    	    request.getContextPath()
    	    + "/login");

    	    return;
    	}

    	User user =
    	(User) session.getAttribute(
    	        "loggedInUser");
        
        



        String action = request.getParameter("action");
        CartDAO cartDAO = new CartDAOImpl();
        ProductDAO productDAO = new ProductDAOImpl();

        int cartId = cartDAO.getCartIdByUserId(user.getUserId());
        if(cartId == 0){
            cartId = cartDAO.createCart(user.getUserId());
        }

        if(action != null) {
            if (request.getParameter("cartItemId") != null) {
                int cartItemId = Integer.parseInt(request.getParameter("cartItemId"));
                List<CartItem> items = cartDAO.getCartItems(cartId);

                if(action.equals("remove")){
                    for (CartItem item : items) {
                        if (item.getCartItemId() == cartItemId) {
                            cartDAO.removeCartItem(cartItemId);
                            break;
                        }
                    }
                } else if(action.equals("increase")){
                    for(CartItem item : items){
                        if(item.getCartItemId() == cartItemId){
                            cartDAO.updateQuantity(cartItemId, item.getQuantity() + 1);
                            break;
                        }
                    }
                } else if(action.equals("decrease")){
                    for(CartItem item : items){
                        if(item.getCartItemId() == cartItemId){
                            if(item.getQuantity() > 1){
                                cartDAO.updateQuantity(cartItemId, item.getQuantity() - 1);
                            }
                            break;
                        }
                    }
                }
            }
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        // =========================================
        // PRODUCT ID (ADD TO CART logic)
        // =========================================

        int productId = Integer.parseInt(request.getParameter("productId"));



        // =========================================
        // QUANTITY
        // =========================================

        int quantity = 1;
        String qty = request.getParameter("quantity");

        if (qty != null && !qty.trim().isEmpty()) {
            if (!com.hidrip.util.ValidationUtil.isValidInt(qty)) {
                response.sendRedirect(request.getContextPath() + "/products");
                return;
            }
            quantity = Integer.parseInt(qty.trim());
        }

        if (quantity <= 0) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }



        // =========================================
        // GET PRODUCT
        // =========================================
        Product product = productDAO.getProductById(productId);
        if(product == null){
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        // (Cart ID is already retrieved/created above)



        String sizeLabel = request.getParameter("size");
        if (sizeLabel == null || sizeLabel.trim().isEmpty()) {
            java.util.List<com.hidrip.model.ProductSize> pSizes = productDAO.getSizesByProductId(productId);
            if (pSizes != null && !pSizes.isEmpty()) {
                sizeLabel = pSizes.get(0).getSizeLabel();
            } else {
                sizeLabel = "Standard";
            }
        }

        // =========================================
        // ADD PRODUCT TO DB CART
        // =========================================

        cartDAO.addToCart(
                cartId,
                productId,
                quantity,
                product.getSellingPrice(),
                sizeLabel.trim());



                // =========================================
                // REDIRECT
                // =========================================

                if (request.getParameter("buyNow") != null) {
                    response.sendRedirect(
                            request.getContextPath()
                            + "/checkout");
                } else {
                    response.sendRedirect(
                            request.getContextPath()
                            + "/cart");
                }
            }

        }
