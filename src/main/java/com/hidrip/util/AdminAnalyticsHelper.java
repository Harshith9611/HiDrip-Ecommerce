package com.hidrip.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminAnalyticsHelper {
    private static final Logger logger = LoggerUtil.getLogger(AdminAnalyticsHelper.class);

    // DTO for Product Sale Analytics
    public static class ProductSale {
        private String name;
        private String brand;
        private int quantity;
        private double sales;

        public ProductSale(String name, String brand, int quantity, double sales) {
            this.name = name;
            this.brand = brand;
            this.quantity = quantity;
            this.sales = sales;
        }
        public String getName() { return name; }
        public String getBrand() { return brand; }
        public int getQuantity() { return quantity; }
        public double getSales() { return sales; }
    }

    // DTO for Customer Spending Analytics
    public static class CustomerSpend {
        private String fullName;
        private String email;
        private int ordersCount;
        private double totalSpend;

        public CustomerSpend(String fullName, String email, int ordersCount, double totalSpend) {
            this.fullName = fullName;
            this.email = email;
            this.ordersCount = ordersCount;
            this.totalSpend = totalSpend;
        }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
        public int getOrdersCount() { return ordersCount; }
        public double getTotalSpend() { return totalSpend; }
    }

    // DTO for Simulated Low Stock Products
    public static class LowStockProduct {
        private String name;
        private String brand;
        private int stockLeft;

        public LowStockProduct(String name, String brand, int stockLeft) {
            this.name = name;
            this.brand = brand;
            this.stockLeft = stockLeft;
        }
        public String getName() { return name; }
        public String getBrand() { return brand; }
        public int getStockLeft() { return stockLeft; }
    }

    // DTO for Coupon Usage
    public static class CouponUsageMetric {
        private String couponCode;
        private int count;

        public CouponUsageMetric(String couponCode, int count) {
            this.couponCode = couponCode;
            this.count = count;
        }
        public String getCouponCode() { return couponCode; }
        public int getCount() { return count; }
    }

    // DTO for Category Revenue
    public static class CategoryRevenue {
        private String categoryName;
        private double revenue;

        public CategoryRevenue(String categoryName, double revenue) {
            this.categoryName = categoryName;
            this.revenue = revenue;
        }
        public String getCategoryName() { return categoryName; }
        public double getRevenue() { return revenue; }
    }

    // DTO for Admin Notifications
    public static class AdminNotification {
        private String type;
        private String message;
        private String link;

        public AdminNotification(String type, String message, String link) {
            this.type = type;
            this.message = message;
            this.link = link;
        }
        public String getType() { return type; }
        public String getMessage() { return message; }
        public String getLink() { return link; }
    }

    // DTO for Admin Activities
    public static class AdminActivity {
        private String title;
        private String detail;
        private String timestamp;
        private String icon;

        public AdminActivity(String title, String detail, String timestamp, String icon) {
            this.title = title;
            this.detail = detail;
            this.timestamp = timestamp;
            this.icon = icon;
        }
        public String getTitle() { return title; }
        public String getDetail() { return detail; }
        public String getTimestamp() { return timestamp; }
        public String getIcon() { return icon; }
    }

    public static String getDateFilterSql(String range, String startDate, String endDate, List<Object> params) {
        if (range == null || range.isEmpty()) {
            return "";
        }
        switch (range.toLowerCase()) {
            case "today":
                return " DATE(order_date) = CURRENT_DATE ";
            case "7days":
                return " order_date >= DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY) ";
            case "30days":
                return " order_date >= DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY) ";
            case "90days":
                return " order_date >= DATE_SUB(CURRENT_DATE, INTERVAL 90 DAY) ";
            case "thisyear":
                return " YEAR(order_date) = YEAR(CURRENT_DATE) ";
            case "custom":
                if (startDate != null && !startDate.isEmpty() && endDate != null && !endDate.isEmpty()) {
                    params.add(startDate + " 00:00:00");
                    params.add(endDate + " 23:59:59");
                    return " order_date BETWEEN ? AND ? ";
                }
                return "";
            default:
                return "";
        }
    }

    public static int getCouponsUsedCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE coupon_code IS NOT NULL";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get coupons used count", e);
        }
        return 0;
    }

    public static int getReviewsCount() {
        String sql = "SELECT COUNT(*) FROM product_reviews";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get reviews count", e);
        }
        return 0;
    }

    public static double getAverageRating() {
        String sql = "SELECT AVG(rating) FROM product_reviews";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get average rating", e);
        }
        return 0.0;
    }

    public static double[] getMonthlyRevenueArray() {
        return getMonthlyRevenueArray(null, null, null);
    }

    public static double[] getMonthlyRevenueArray(String range, String start, String end) {
        double[] revenue = new double[12];
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);
        
        String sql = "SELECT MONTH(order_date) AS m, SUM(final_amount) AS val FROM orders";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter;
        } else {
            sql += " WHERE YEAR(order_date) = YEAR(CURRENT_DATE)";
        }
        sql += " GROUP BY MONTH(order_date)";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int month = rs.getInt("m");
                    if (month >= 1 && month <= 12) {
                        revenue[month - 1] = rs.getDouble("val");
                    }
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get monthly revenue array", e);
        }
        return revenue;
    }

    public static int[] getMonthlyOrdersArray() {
        return getMonthlyOrdersArray(null, null, null);
    }

    public static int[] getMonthlyOrdersArray(String range, String start, String end) {
        int[] orders = new int[12];
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);
        
        String sql = "SELECT MONTH(order_date) AS m, COUNT(*) AS val FROM orders";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter;
        } else {
            sql += " WHERE YEAR(order_date) = YEAR(CURRENT_DATE)";
        }
        sql += " GROUP BY MONTH(order_date)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int month = rs.getInt("m");
                    if (month >= 1 && month <= 12) {
                        orders[month - 1] = rs.getInt("val");
                    }
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get monthly orders array", e);
        }
        return orders;
    }

    public static Map<String, Integer> getOrderStatusCounts() {
        return getOrderStatusCounts(null, null, null);
    }

    public static Map<String, Integer> getOrderStatusCounts(String range, String start, String end) {
        Map<String, Integer> statusMap = new HashMap<>();
        statusMap.put("PLACED", 0);
        statusMap.put("PACKED", 0);
        statusMap.put("SHIPPED", 0);
        statusMap.put("DELIVERED", 0);
        statusMap.put("CANCELLED", 0);

        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);

        String sql = "SELECT order_status, COUNT(*) AS val FROM orders";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter;
        }
        sql += " GROUP BY order_status";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    statusMap.put(rs.getString("order_status").toUpperCase(), rs.getInt("val"));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get order status counts", e);
        }
        return statusMap;
    }

    public static List<ProductSale> getTopSellingProducts() {
        return getTopSellingProducts(null, null, null);
    }

    public static List<ProductSale> getTopSellingProducts(String range, String start, String end) {
        List<ProductSale> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);

        String sql = "SELECT p.product_name, p.brand, SUM(oi.quantity) AS qty, SUM(oi.quantity * oi.unit_price) AS sales "
                   + "FROM order_items oi "
                   + "JOIN products p ON oi.product_id = p.product_id "
                   + "JOIN orders o ON oi.order_id = o.order_id ";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter.replace("order_date", "o.order_date");
        }
        sql += " GROUP BY p.product_id, p.product_name, p.brand ORDER BY qty DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductSale(
                        rs.getString("product_name"),
                        rs.getString("brand"),
                        rs.getInt("qty"),
                        rs.getDouble("sales")
                    ));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get top selling products", e);
        }
        return list;
    }

    public static List<CustomerSpend> getTopCustomers() {
        return getTopCustomers(null, null, null);
    }

    public static List<CustomerSpend> getTopCustomers(String range, String start, String end) {
        List<CustomerSpend> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);

        String sql = "SELECT u.full_name, u.email, COUNT(o.order_id) AS cnt, SUM(o.final_amount) AS spend "
                   + "FROM orders o "
                   + "JOIN users u ON o.user_id = u.user_id ";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter.replace("order_date", "o.order_date");
        }
        sql += " GROUP BY u.user_id, u.full_name, u.email ORDER BY spend DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CustomerSpend(
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getInt("cnt"),
                        rs.getDouble("spend")
                    ));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get top customers", e);
        }
        return list;
    }

    public static List<LowStockProduct> getLowStockProducts() {
        List<LowStockProduct> list = new ArrayList<>();
        String sql = "SELECT p.product_name, p.brand, ps.size_label, ps.stock_quantity " +
                     "FROM product_sizes ps " +
                     "JOIN products p ON ps.product_id = p.product_id " +
                     "WHERE ps.stock_quantity <= ? AND ps.is_available = 1 " +
                     "ORDER BY ps.stock_quantity ASC LIMIT 5";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, InventoryConfig.LOW_STOCK_THRESHOLD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nameWithSize = rs.getString("product_name") + " (" + rs.getString("size_label") + ")";
                    list.add(new LowStockProduct(
                        nameWithSize,
                        rs.getString("brand"),
                        rs.getInt("stock_quantity")
                    ));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get low stock products", e);
        }
        return list;
    }

    public static List<CouponUsageMetric> getCouponUsageMetrics() {
        return getCouponUsageMetrics(null, null, null);
    }

    public static List<CouponUsageMetric> getCouponUsageMetrics(String range, String start, String end) {
        List<CouponUsageMetric> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);

        String sql = "SELECT coupon_code, COUNT(*) AS cnt FROM orders";
        if (!filter.isEmpty()) {
            sql += " WHERE coupon_code IS NOT NULL AND " + filter;
        } else {
            sql += " WHERE coupon_code IS NOT NULL";
        }
        sql += " GROUP BY coupon_code ORDER BY cnt DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CouponUsageMetric(
                        rs.getString("coupon_code"),
                        rs.getInt("cnt")
                    ));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get coupon usage metrics", e);
        }
        return list;
    }

    public static int getDistinctPurchasersCount() {
        String sql = "SELECT COUNT(DISTINCT user_id) FROM orders";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get distinct purchasers count", e);
        }
        return 0;
    }

    public static int getTodayOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE DATE(order_date) = CURRENT_DATE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get today's orders count", e);
        }
        return 0;
    }

    public static double getTodayRevenue() {
        String sql = "SELECT SUM(final_amount) FROM orders WHERE DATE(order_date) = CURRENT_DATE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get today's revenue", e);
        }
        return 0.0;
    }

    public static int getPendingOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'PLACED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get pending orders count", e);
        }
        return 0;
    }

    public static int getDeliveredOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'DELIVERED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get delivered orders count", e);
        }
        return 0;
    }

    public static int getCancelledOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'CANCELLED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get cancelled orders count", e);
        }
        return 0;
    }

    public static double getAverageOrderValue() {
        String sql = "SELECT AVG(final_amount) FROM orders";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get average order value", e);
        }
        return 0.0;
    }

    public static int getReturningCustomersCount() {
        String sql = "SELECT COUNT(*) FROM (SELECT user_id FROM orders GROUP BY user_id HAVING COUNT(order_id) > 1) temp";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get returning customers count", e);
        }
        return 0;
    }

    public static String getBestSellingCategory() {
        String sql = "SELECT c.category_name "
                   + "FROM order_items oi "
                   + "JOIN products p ON oi.product_id = p.product_id "
                   + "JOIN categories c ON p.category_id = c.category_id "
                   + "GROUP BY c.category_id, c.category_name "
                   + "ORDER BY SUM(oi.quantity) DESC "
                   + "LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getString("category_name");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get best selling category", e);
        }
        return "N/A";
    }

    public static List<CategoryRevenue> getRevenueByCategory() {
        return getRevenueByCategory(null, null, null);
    }

    public static List<CategoryRevenue> getRevenueByCategory(String range, String start, String end) {
        List<CategoryRevenue> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);

        String sql = "SELECT c.category_name, SUM(oi.quantity * oi.unit_price) AS rev "
                   + "FROM order_items oi "
                   + "JOIN products p ON oi.product_id = p.product_id "
                   + "JOIN categories c ON p.category_id = c.category_id "
                   + "JOIN orders o ON oi.order_id = o.order_id ";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter.replace("order_date", "o.order_date");
        }
        sql += " GROUP BY c.category_id, c.category_name ORDER BY rev DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CategoryRevenue(rs.getString("category_name"), rs.getDouble("rev")));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get category revenue breakdown", e);
        }
        return list;
    }

    public static Map<String, Integer> getPaymentMethodDistribution() {
        return getPaymentMethodDistribution(null, null, null);
    }

    public static Map<String, Integer> getPaymentMethodDistribution(String range, String start, String end) {
        Map<String, Integer> map = new HashMap<>();
        List<Object> params = new ArrayList<>();
        String filter = getDateFilterSql(range, start, end, params);

        String sql = "SELECT payment_method, COUNT(*) AS cnt FROM orders";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter;
        }
        sql += " GROUP BY payment_method";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String method = rs.getString("payment_method");
                    if (method == null || method.trim().isEmpty()) method = "UNKNOWN";
                    map.put(method.toUpperCase(), rs.getInt("cnt"));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get payment method distribution", e);
        }
        return map;
    }

    public static double getMonthlyGrowthPercentage() {
        String sql = "SELECT "
                   + "COALESCE(SUM(CASE WHEN MONTH(order_date) = MONTH(CURRENT_DATE) AND YEAR(order_date) = YEAR(CURRENT_DATE) THEN final_amount ELSE 0 END), 0) AS curr, "
                   + "COALESCE(SUM(CASE WHEN MONTH(order_date) = MONTH(DATE_SUB(CURRENT_DATE, INTERVAL 1 MONTH)) AND YEAR(order_date) = YEAR(DATE_SUB(CURRENT_DATE, INTERVAL 1 MONTH)) THEN final_amount ELSE 0 END), 0) AS prev "
                   + "FROM orders";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double curr = rs.getDouble("curr");
                double prev = rs.getDouble("prev");
                if (prev > 0) {
                    return ((curr - prev) / prev) * 100.0;
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get monthly growth percentage", e);
        }
        return 0.0;
    }

    public static int getConfirmedOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'CONFIRMED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get confirmed orders count", e);
        }
        return 0;
    }

    public static int getPackedOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'PACKED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get packed orders count", e);
        }
        return 0;
    }

    public static int getShippedOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'SHIPPED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get shipped orders count", e);
        }
        return 0;
    }

    public static int getOutOfDeliveryOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = 'OUT_FOR_DELIVERY' OR order_status = 'OUT FOR DELIVERY'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get out of delivery orders count", e);
        }
        return 0;
    }

    public static int getNewCustomersCount() {
        String sql = "SELECT COUNT(*) FROM users u WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.user_id)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get new customers count", e);
        }
        return 0;
    }

    public static int[] getCustomerGrowthArray() {
        int[] growth = new int[12];
        String sql = "SELECT MONTH(created_at) AS m, COUNT(*) AS cnt "
                   + "FROM users "
                   + "WHERE YEAR(created_at) = YEAR(CURRENT_DATE) "
                   + "GROUP BY MONTH(created_at)";
        int[] monthlyRegistrations = new int[12];
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int month = rs.getInt("m");
                if (month >= 1 && month <= 12) {
                    monthlyRegistrations[month - 1] = rs.getInt("cnt");
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get customer registrations", e);
        }
        
        int cumulative = 0;
        String baseSql = "SELECT COUNT(*) FROM users WHERE YEAR(created_at) < YEAR(CURRENT_DATE)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(baseSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                cumulative = rs.getInt(1);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get base user count", e);
        }
        
        for (int i = 0; i < 12; i++) {
            cumulative += monthlyRegistrations[i];
            growth[i] = cumulative;
        }
        return growth;
    }

    public static List<AdminNotification> getNotifications() {
        List<AdminNotification> list = new ArrayList<>();
        
        // 1. Low stock
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT ps.product_id, p.product_name, ps.size_label, ps.stock_quantity " +
                 "FROM product_sizes ps " +
                 "JOIN products p ON ps.product_id = p.product_id " +
                 "WHERE ps.stock_quantity <= ? AND ps.is_available = 1"
             )) {
            ps.setInt(1, InventoryConfig.LOW_STOCK_THRESHOLD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String pName = rs.getString("product_name");
                    String size = rs.getString("size_label");
                    int qty = rs.getInt("stock_quantity");
                    int pid = rs.getInt("product_id");

                    String prioritySymbol = (qty == 0) ? "🔴" : "🟠";
                    String message = prioritySymbol + " " + pName + " (" + size + ") - " + (qty == 0 ? "Out of Stock" : "Only " + qty + " items left");
                    list.add(new AdminNotification("LOW_STOCK", message, "/admin/edit-product?id=" + pid));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get low stock notification", e);
        }

        // 2. Pending Orders
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM orders WHERE order_status = 'PLACED'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt(1);
                if (count > 0) {
                    list.add(new AdminNotification("PENDING_ORDERS", count + " new orders are pending fulfillment.", "/admin/orders"));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get pending orders notification", e);
        }

        // 3. Expiring Coupons
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM coupon_codes WHERE expiry_date <= DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY) AND expiry_date >= CURRENT_DATE AND is_active = 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt(1);
                if (count > 0) {
                    list.add(new AdminNotification("EXPIRING_COUPONS", count + " active coupons are expiring soon.", "/admin/coupons"));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get expiring coupons notification", e);
        }

        // 4. New Reviews
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM product_reviews WHERE created_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY)");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt(1);
                if (count > 0) {
                    list.add(new AdminNotification("NEW_REVIEWS", count + " reviews have been posted this week.", "/admin/reviews"));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get new reviews notification", e);
        }

        // 5. New Users
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM users WHERE created_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY)");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt(1);
                if (count > 0) {
                    list.add(new AdminNotification("NEW_USERS", count + " new customers registered recently.", "/admin/users"));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get new users notification", e);
        }

        return list;
    }

    public static List<AdminActivity> getActivityTimeline() {
        List<AdminActivity> list = new ArrayList<>();
        
        // 1. Fetch latest orders
        String sqlOrders = "SELECT order_id, order_date, final_amount, order_status FROM orders ORDER BY order_date DESC LIMIT 5";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlOrders);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AdminActivity(
                    "Order #" + rs.getInt("order_id") + " Placed",
                    "Amount: ₹" + rs.getDouble("final_amount") + " | Status: " + rs.getString("order_status"),
                    rs.getTimestamp("order_date").toString(),
                    "fa-cart-shopping"
                ));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get order activities", e);
        }

        // 2. Fetch latest reviews
        String sqlReviews = "SELECT r.review_title, r.rating, r.created_at, u.full_name FROM product_reviews r JOIN users u ON r.user_id = u.user_id ORDER BY r.created_at DESC LIMIT 5";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlReviews);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AdminActivity(
                    "New Review Added",
                    "Customer: " + rs.getString("full_name") + " | Title: " + rs.getString("review_title") + " | Rating: " + rs.getInt("rating") + "/5",
                    rs.getTimestamp("created_at").toString(),
                    "fa-star"
                ));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get review activities", e);
        }

        list.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        if (list.size() > 8) {
            return list.subList(0, 8);
        }
        return list;
    }
}
