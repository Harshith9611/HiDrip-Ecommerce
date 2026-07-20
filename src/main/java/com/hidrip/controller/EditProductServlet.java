package com.hidrip.controller;

import java.io.IOException;
import java.util.List;

import com.hidrip.dao.ProductDAO;

import com.hidrip.dao.impl.ProductDAOImpl;

import com.hidrip.model.Product;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;



@WebServlet("/admin/edit-product")
public class EditProductServlet
extends HttpServlet {

    private static final long
    serialVersionUID = 1L;





    // =========================================
    // LOAD PRODUCT
    // =========================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)

            throws ServletException,
                   IOException {

        int productId =
                Integer.parseInt(
                request.getParameter(
                        "id"));



        ProductDAO productDAO =
                new ProductDAOImpl();



        Product product =
                productDAO.getProductById(
                        productId);



        List<com.hidrip.model.ProductSize> sizes = productDAO.getProductSizes(productId);
        List<com.hidrip.model.InventoryHistory> history = productDAO.getInventoryHistory(productId, 20);

        request.setAttribute("product", product);
        request.setAttribute("sizes", sizes);
        request.setAttribute("inventoryHistory", history);

        request.getRequestDispatcher(
        "/WEB-INF/admin/edit-product.jsp")
        .forward(request,
                 response);
    }





    // =========================================
    // UPDATE PRODUCT
    // =========================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)

            throws ServletException,
                   IOException {

        String productIdStr = request.getParameter("productId");
        String categoryIdStr = request.getParameter("categoryId");
        String productName = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("productName"));
        String brand = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("brand"));
        String description = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("description"));
        String priceStr = request.getParameter("price");
        String discountPercentStr = request.getParameter("discountPercent");
        String imageUrl = com.hidrip.util.ValidationUtil.sanitize(request.getParameter("imageUrl"));

        java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(EditProductServlet.class);

        if (!com.hidrip.util.ValidationUtil.isValidInt(productIdStr)) {
             response.sendRedirect(request.getContextPath() + "/admin/products");
             return;
        }

        ProductDAO productDAO = new ProductDAOImpl();

        Product formProduct = new Product();
        if (com.hidrip.util.ValidationUtil.isValidInt(productIdStr)) formProduct.setProductId(Integer.parseInt(productIdStr));
        if (com.hidrip.util.ValidationUtil.isValidInt(categoryIdStr)) formProduct.setCategoryId(Integer.parseInt(categoryIdStr));
        formProduct.setProductName(productName != null ? productName : "");
        formProduct.setBrand(brand != null ? brand : "");
        formProduct.setDescription(description != null ? description : "");
        if (com.hidrip.util.ValidationUtil.isValidDouble(priceStr)) formProduct.setPrice(Double.parseDouble(priceStr));
        if (com.hidrip.util.ValidationUtil.isValidDouble(discountPercentStr)) formProduct.setDiscountPercent(Double.parseDouble(discountPercentStr));
        formProduct.setImageUrl(imageUrl != null ? imageUrl : "");

        if (com.hidrip.util.ValidationUtil.isEmpty(productName) || com.hidrip.util.ValidationUtil.isEmpty(brand) || com.hidrip.util.ValidationUtil.isEmpty(description)) {
            request.setAttribute("errorMessage", "Product name, brand, and description are required.");
            request.setAttribute("product", formProduct);
            request.getRequestDispatcher("/WEB-INF/admin/edit-product.jsp").forward(request, response);
            return;
        }

        if (!com.hidrip.util.ValidationUtil.isValidInt(categoryIdStr) || !com.hidrip.util.ValidationUtil.isValidDouble(priceStr) || !com.hidrip.util.ValidationUtil.isValidDouble(discountPercentStr)) {
            request.setAttribute("errorMessage", "Invalid numeric values for Category, Price, or Discount.");
            request.setAttribute("product", formProduct);
            request.getRequestDispatcher("/WEB-INF/admin/edit-product.jsp").forward(request, response);
            return;
        }

        int productId = Integer.parseInt(productIdStr);
        int categoryId = Integer.parseInt(categoryIdStr);
        double price = Double.parseDouble(priceStr);
        double discountPercent = Double.parseDouble(discountPercentStr);

        if (price <= 0) {
            request.setAttribute("errorMessage", "Price must be greater than 0.");
            request.setAttribute("product", formProduct);
            request.getRequestDispatcher("/WEB-INF/admin/edit-product.jsp").forward(request, response);
            return;
        }

        if (discountPercent < 0 || discountPercent > 100) {
            request.setAttribute("errorMessage", "Discount must be between 0 and 100.");
            request.setAttribute("product", formProduct);
            request.getRequestDispatcher("/WEB-INF/admin/edit-product.jsp").forward(request, response);
            return;
        }
        
        if (com.hidrip.util.ValidationUtil.isEmpty(imageUrl)) {
            request.setAttribute("errorMessage", "Image URL is required.");
            request.setAttribute("product", formProduct);
            request.getRequestDispatcher("/WEB-INF/admin/edit-product.jsp").forward(request, response);
            return;
        }



        Product product =
                new Product();



        product.setProductId(
                productId);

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




        productDAO.updateProduct(product);
        logger.info("Updated product ID: " + productId);

        response.sendRedirect(
                request.getContextPath()
                + "/admin/products");
    }

}
