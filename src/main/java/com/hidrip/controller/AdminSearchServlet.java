package com.hidrip.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.hidrip.model.Order;
import com.hidrip.model.Product;
import com.hidrip.model.User;
import com.hidrip.util.DBConnection;
import com.hidrip.util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/search")
public class AdminSearchServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(AdminSearchServlet.class);

    public static class CouponSearchResult {
        private int id;
        private String code;
        private String name;
        private double discount;

        public CouponSearchResult(int id, String code, String name, double discount) {
            this.id = id;
            this.code = code;
            this.name = name;
            this.discount = discount;
        }
        public int getId() { return id; }
        public String getCode() { return code; }
        public String getName() { return name; }
        public double getDiscount() { return discount; }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String query = request.getParameter("query");
        if (query == null) query = "";
        query = query.trim();

        List<Product> products = new ArrayList<>();
        List<Order> orders = new ArrayList<>();
        List<User> users = new ArrayList<>();
        List<CouponSearchResult> coupons = new ArrayList<>();

        if (!query.isEmpty()) {
            String likeQuery = "%" + query + "%";

            // 1. Search Products
            String sqlProd = "SELECT * FROM products WHERE product_name LIKE ? OR brand LIKE ? LIMIT 10";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sqlProd)) {
                ps.setString(1, likeQuery);
                ps.setString(2, likeQuery);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Product p = new Product();
                        p.setProductId(rs.getInt("product_id"));
                        p.setProductName(rs.getString("product_name"));
                        p.setBrand(rs.getString("brand"));
                        p.setPrice(rs.getDouble("price"));
                        products.add(p);
                    }
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to search products", e);
            }

            // 2. Search Orders
            String sqlOrders = "SELECT * FROM orders WHERE order_status LIKE ? ";
            boolean isNumeric = query.matches("\\d+");
            if (isNumeric) {
                sqlOrders += " OR order_id = ? ";
            }
            sqlOrders += " LIMIT 10";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sqlOrders)) {
                ps.setString(1, likeQuery);
                if (isNumeric) {
                    ps.setInt(2, Integer.parseInt(query));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Order o = new Order();
                        o.setOrderId(rs.getInt("order_id"));
                        o.setUserId(rs.getInt("user_id"));
                        o.setTotalAmount(rs.getDouble("total_amount"));
                        o.setOrderStatus(rs.getString("order_status"));
                        o.setOrderDate(rs.getTimestamp("order_date"));
                        orders.add(o);
                    }
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to search orders", e);
            }

            // 3. Search Users
            String sqlUsers = "SELECT * FROM users WHERE email LIKE ? OR full_name LIKE ? LIMIT 10";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sqlUsers)) {
                ps.setString(1, likeQuery);
                ps.setString(2, likeQuery);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        User u = new User();
                        u.setUserId(rs.getInt("user_id"));
                        u.setFullName(rs.getString("full_name"));
                        u.setEmail(rs.getString("email"));
                        users.add(u);
                    }
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to search users", e);
            }

            // 4. Search Coupons
            String sqlCoupons = "SELECT * FROM coupon_codes WHERE coupon_code LIKE ? LIMIT 10";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sqlCoupons)) {
                ps.setString(1, likeQuery);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        coupons.add(new CouponSearchResult(
                            rs.getInt("coupon_id"),
                            rs.getString("coupon_code"),
                            rs.getString("coupon_name"),
                            rs.getDouble("discount_value")
                        ));
                    }
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to search coupons", e);
            }
        }

        request.setAttribute("query", query);
        request.setAttribute("products", products);
        request.setAttribute("orders", orders);
        request.setAttribute("users", users);
        request.setAttribute("coupons", coupons);

        logger.info("[AdminSearchServlet] Search completed for query: " + query);

        request.getRequestDispatcher("/WEB-INF/admin/search-results.jsp").forward(request, response);
    }
}
