package com.hidrip.controller;

import java.io.IOException;

import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.impl.ProductDAOImpl;

import com.hidrip.model.Product;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;



@WebServlet("/admin/add-product")
public class AddProductServlet
extends HttpServlet {

    private static final long
    serialVersionUID = 1L;


   


    // =========================================
    // LOAD PAGE
    // =========================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)

            throws ServletException,
                   IOException {

        request.getRequestDispatcher(
        "/WEB-INF/admin/add-product.jsp")
        .forward(request,
                 response);
    }





    // =========================================
    // ADD PRODUCT
    // =========================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)

            throws ServletException,
                   IOException {

        String categoryIdStr = request.getParameter("categoryId");
        String productName = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("productName"));
        String brand = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("brand"));
        String description = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("description"));
        String priceStr = request.getParameter("price");
        String discountPercentStr = request.getParameter("discountPercent");
        String imageUrl = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("imageUrl"));

        request.setAttribute("categoryId", categoryIdStr);
        request.setAttribute("productName", productName);
        request.setAttribute("brand", brand);
        request.setAttribute("description", description);
        request.setAttribute("price", priceStr);
        request.setAttribute("discountPercent", discountPercentStr);
        request.setAttribute("imageUrl", imageUrl);

        java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(AddProductServlet.class);

        if (com.hidrip.util.ValidationUtil.isEmpty(productName) || com.hidrip.util.ValidationUtil.isEmpty(brand) || com.hidrip.util.ValidationUtil.isEmpty(description)) {
            request.setAttribute("errorMessage", "Product name, brand, and description are required.");
            request.getRequestDispatcher("/WEB-INF/admin/add-product.jsp").forward(request, response);
            return;
        }

        if (!com.hidrip.util.ValidationUtil.isValidInt(categoryIdStr) || !com.hidrip.util.ValidationUtil.isValidDouble(priceStr) || !com.hidrip.util.ValidationUtil.isValidDouble(discountPercentStr)) {
            request.setAttribute("errorMessage", "Invalid numeric values for Category, Price, or Discount.");
            request.getRequestDispatcher("/WEB-INF/admin/add-product.jsp").forward(request, response);
            return;
        }

        int categoryId = Integer.parseInt(categoryIdStr);
        double price = Double.parseDouble(priceStr);
        double discountPercent = Double.parseDouble(discountPercentStr);

        if (price <= 0) {
            request.setAttribute("errorMessage", "Price must be greater than 0.");
            request.getRequestDispatcher("/WEB-INF/admin/add-product.jsp").forward(request, response);
            return;
        }

        if (discountPercent < 0 || discountPercent > 100) {
            request.setAttribute("errorMessage", "Discount must be between 0 and 100.");
            request.getRequestDispatcher("/WEB-INF/admin/add-product.jsp").forward(request, response);
            return;
        }
        
        if (com.hidrip.util.ValidationUtil.isEmpty(imageUrl)) {
            request.setAttribute("errorMessage", "Image URL is required.");
            request.getRequestDispatcher("/WEB-INF/admin/add-product.jsp").forward(request, response);
            return;
        }



        // =========================================
        // CREATE PRODUCT
        // =========================================

        Product product =
                new Product();



        product.setCategoryId(
                categoryId);

        product.setProductName(
                productName);

        product.setBrand(
                brand);

        product.setDescription(
                description);

        product.setPrice(
                price);

        product.setDiscountPercent(
                discountPercent);

        product.setImageUrl(
                imageUrl);
        
        product.setIsActive(1);




        // =========================================
        // SAVE PRODUCT
        // =========================================

        ProductDAO productDAO =
                new ProductDAOImpl();



        productDAO.addProduct(
                product);




        // =========================================
        // REDIRECT
        // =========================================

        logger.info("Added new product: " + productName);
        response.sendRedirect(
                request.getContextPath()
                + "/admin/products");
    }

}
