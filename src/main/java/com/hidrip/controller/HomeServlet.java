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

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        ProductDAO productDAO = new ProductDAOImpl();

        // 1. Existing home products
        List<Product> products = productDAO.getAllProducts();
        request.setAttribute("products", products);

        // 2. Trending Now products (limit 8)
        List<Product> trendingProducts = productDAO.getTrendingProducts();
        request.setAttribute("trendingProducts", trendingProducts);

        // 3. New Arrivals products (limit 8)
        List<Product> newArrivals = productDAO.getNewArrivals(8);
        request.setAttribute("newArrivals", newArrivals);

        // 4. Recently Viewed products (limit 10)
        List<Product> recentlyViewedProducts = new java.util.ArrayList<>();
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (session != null) {
            com.hidrip.util.RecentlyViewedManager rvm = 
                (com.hidrip.util.RecentlyViewedManager) session.getAttribute("recentlyViewedManager");
            if (rvm != null) {
                List<Integer> rvIds = rvm.getRecentlyViewed();
                if (!rvIds.isEmpty()) {
                    recentlyViewedProducts = productDAO.getProductsByIds(rvIds);
                }
            }
        }
        request.setAttribute("recentlyViewedProducts", recentlyViewedProducts);

        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
