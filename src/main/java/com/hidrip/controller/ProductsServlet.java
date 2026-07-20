package com.hidrip.controller;

import java.io.IOException;
import java.util.List;

import com.hidrip.dao.CategoryDAO;
import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.impl.CategoryDAOImpl;
import com.hidrip.dao.impl.ProductDAOImpl;
import com.hidrip.model.Category;
import com.hidrip.model.Product;
import com.hidrip.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/products")
public class ProductsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 12;
    private static final java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(ProductsServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ProductDAO productDAO = new ProductDAOImpl();
        CategoryDAO categoryDAO = new CategoryDAOImpl();

        // 1. Parsing Filters
        String keyword = ValidationUtil.sanitize(request.getParameter("keyword"));
        if (keyword.length() > 50) {
            keyword = keyword.substring(0, 50);
        }

        Integer categoryId = null;
        String categoryIdParam = request.getParameter("categoryId");
        if (categoryIdParam != null && !categoryIdParam.trim().isEmpty() && ValidationUtil.isValidInt(categoryIdParam)) {
            categoryId = Integer.parseInt(categoryIdParam);
        }

        String brand = ValidationUtil.sanitize(request.getParameter("brand"));
        if (brand.length() > 50) {
            brand = brand.substring(0, 50);
        }

        String size = ValidationUtil.sanitize(request.getParameter("size"));

        Double minPrice = null;
        String minPriceParam = request.getParameter("minPrice");
        if (minPriceParam != null && !minPriceParam.trim().isEmpty() && ValidationUtil.isValidDouble(minPriceParam)) {
            minPrice = Double.parseDouble(minPriceParam);
        }

        Double maxPrice = null;
        String maxPriceParam = request.getParameter("maxPrice");
        if (maxPriceParam != null && !maxPriceParam.trim().isEmpty() && ValidationUtil.isValidDouble(maxPriceParam)) {
            maxPrice = Double.parseDouble(maxPriceParam);
        }

        Double minDiscount = null;
        String minDiscountParam = request.getParameter("minDiscount");
        if (minDiscountParam != null && !minDiscountParam.trim().isEmpty() && ValidationUtil.isValidDouble(minDiscountParam)) {
            minDiscount = Double.parseDouble(minDiscountParam);
        }

        Double minRating = null;
        String minRatingParam = request.getParameter("minRating");
        if (minRatingParam != null && !minRatingParam.trim().isEmpty() && ValidationUtil.isValidDouble(minRatingParam)) {
            minRating = Double.parseDouble(minRatingParam);
        }

        Boolean inStockOnly = false;
        String inStockParam = request.getParameter("inStock");
        if (inStockParam != null && "true".equalsIgnoreCase(inStockParam)) {
            inStockOnly = true;
        }

        Boolean newArrivalsOnly = false;
        String newArrivalsParam = request.getParameter("newArrivals");
        if (newArrivalsParam != null && "true".equalsIgnoreCase(newArrivalsParam)) {
            newArrivalsOnly = true;
        }

        // 2. Sorting
        String sortBy = ValidationUtil.sanitize(request.getParameter("sortBy"));
        if (sortBy.isEmpty()) {
            sortBy = "newest";
        }

        // 3. Pagination Offset Math
        int page = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.trim().isEmpty() && ValidationUtil.isValidInt(pageParam)) {
            page = Integer.parseInt(pageParam);
            if (page < 1) {
                page = 1;
            }
        }
        int offset = (page - 1) * PAGE_SIZE;

        // 4. Executing Dynamic Queries
        List<Product> products = productDAO.getDiscoveredProducts(keyword, categoryId, brand, size, 
                                                                  minPrice, maxPrice, minDiscount, minRating, 
                                                                  inStockOnly, newArrivalsOnly, sortBy, PAGE_SIZE, offset);
        
        int totalProducts = productDAO.getDiscoveredProductsCount(keyword, categoryId, brand, size, 
                                                                 minPrice, maxPrice, minDiscount, minRating, 
                                                                 inStockOnly, newArrivalsOnly);
        
        int totalPages = (int) Math.ceil((double) totalProducts / PAGE_SIZE);
        if (totalPages < 1) {
            totalPages = 1;
        }

        // 5. Loading sidebar data
        List<Category> categories = categoryDAO.getActiveCategories();
        List<String> brands = productDAO.getUniqueBrands();

        // 6. Set Request Attributes
        request.setAttribute("products", products);
        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        
        // Retain Filter State
        request.setAttribute("keyword", keyword);
        request.setAttribute("currentCategoryId", categoryId);
        request.setAttribute("currentBrand", brand);
        request.setAttribute("currentSize", size);
        request.setAttribute("currentMinPrice", minPrice);
        request.setAttribute("currentMaxPrice", maxPrice);
        request.setAttribute("currentMinDiscount", minDiscount);
        request.setAttribute("currentMinRating", minRating);
        request.setAttribute("currentInStock", inStockOnly);
        request.setAttribute("currentNewArrivals", newArrivalsOnly);
        request.setAttribute("currentSort", sortBy);

        logger.info("ProductsServlet: products size = " + products.size());
        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
    }
}
