package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.hidrip.dao.OrderDAO;
import com.hidrip.model.Order;
import com.hidrip.model.OrderItem;
import com.hidrip.model.Product;
import com.hidrip.util.DBConnection;

public class OrderDAOImpl implements OrderDAO {

    // =========================================
    // CREATE ORDER
    // =========================================
    @Override
    public int createOrder(Order order) {
        int orderId = 0;
        String sql = "INSERT INTO orders (user_id, total_amount, payment_method, order_status, delivery_address, subtotal, coupon_code, coupon_discount, delivery_fee, final_amount, payment_gateway, payment_status, razorpay_order_id, razorpay_payment_id, razorpay_signature, transaction_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setDouble(2, order.getTotalAmount());
            ps.setString(3, order.getPaymentMethod());
            ps.setString(4, order.getOrderStatus());
            ps.setString(5, order.getDeliveryAddress());
            ps.setDouble(6, order.getSubtotal());
            ps.setString(7, order.getCouponCode());
            ps.setDouble(8, order.getCouponDiscount());
            ps.setDouble(9, order.getDeliveryFee());
            ps.setDouble(10, order.getFinalAmount());
            ps.setString(11, order.getPaymentGateway() != null ? order.getPaymentGateway() : "COD");
            ps.setString(12, order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING");
            ps.setString(13, order.getRazorpayOrderId());
            ps.setString(14, order.getRazorpayPaymentId());
            ps.setString(15, order.getRazorpaySignature());
            ps.setTimestamp(16, order.getTransactionTime());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        orderId = rs.getInt(1);
                    }
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return orderId;
    }

    // Helper to map order properties and apply fallbacks for legacy orders
    private Order mapOrder(ResultSet rs, boolean loadItems) throws Exception {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setDeliveryAddress(rs.getString("delivery_address"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setTrackingNumber(rs.getString("tracking_number"));
        order.setCourierPartner(rs.getString("courier_partner"));
        order.setEstimatedDeliveryDate(rs.getDate("estimated_delivery_date"));
        
        // Map new payment gateway properties with fallbacks
        String gateway = rs.getString("payment_gateway");
        if (rs.wasNull() || gateway == null) {
            gateway = "COD";
        }
        order.setPaymentGateway(gateway);

        String status = rs.getString("payment_status");
        if (rs.wasNull() || status == null) {
            status = "PENDING";
        }
        order.setPaymentStatus(status);

        order.setRazorpayOrderId(rs.getString("razorpay_order_id"));
        order.setRazorpayPaymentId(rs.getString("razorpay_payment_id"));
        order.setRazorpaySignature(rs.getString("razorpay_signature"));
        order.setTransactionTime(rs.getTimestamp("transaction_time"));
        order.setWarehouse(rs.getString("warehouse"));

        if (loadItems) {
            List<OrderItem> items = getOrderItems(order.getOrderId());
            order.setOrderItems(items);
        }

        double subtotal = rs.getDouble("subtotal");
        double finalAmount = rs.getDouble("final_amount");
        double couponDiscount = rs.getDouble("coupon_discount");
        double deliveryFee = rs.getDouble("delivery_fee");
        String couponCode = rs.getString("coupon_code");

        // Check if legacy order (pricing fields are unset or NULL)
        if (rs.wasNull() || subtotal <= 0.0 || finalAmount <= 0.0) {
            // Compute subtotal from items if not already loaded, otherwise use loaded items
            List<OrderItem> items = order.getOrderItems();
            if (items == null) {
                items = getOrderItems(order.getOrderId());
            }
            double calculatedSubtotal = 0.0;
            for (OrderItem item : items) {
                calculatedSubtotal += item.getUnitPrice() * item.getQuantity();
            }
            if (calculatedSubtotal <= 0.0) {
                calculatedSubtotal = order.getTotalAmount();
            }
            subtotal = calculatedSubtotal;
            finalAmount = order.getTotalAmount();

            // Pricing standard: Subtotal < 500 => Delivery Fee = 40, else FREE (0)
            if (subtotal < 500.0) {
                deliveryFee = 40.0;
            } else {
                deliveryFee = 0.0;
            }

            // coupon_discount formula: coupon_discount = subtotal + delivery_fee - final_amount
            couponDiscount = subtotal + deliveryFee - finalAmount;
            if (couponDiscount <= 0.0) {
                couponDiscount = 0.0;
                couponCode = null;
            } else {
                couponCode = "Promotion Applied";
            }
        }

        order.setSubtotal(subtotal);
        order.setCouponCode(couponCode);
        order.setCouponDiscount(couponDiscount);
        order.setDeliveryFee(deliveryFee);
        order.setFinalAmount(finalAmount);

        return order;
    }

    // =========================================
    // ADD ORDER ITEM
    // =========================================
    @Override
    public boolean addOrderItem(OrderItem item) {
        boolean status = false;
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price, size_label) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            String resolvedSize = item.getSizeLabel();
            if (resolvedSize == null || resolvedSize.trim().isEmpty()) {
                String q = "SELECT size_label FROM product_sizes WHERE product_id=? ORDER BY product_size_id LIMIT 1";
                try (PreparedStatement psDefault = con.prepareStatement(q)) {
                    psDefault.setInt(1, item.getProductId());
                    try (ResultSet rsDefault = psDefault.executeQuery()) {
                        if (rsDefault.next()) {
                            resolvedSize = rsDefault.getString("size_label");
                        }
                    }
                }
            }
            if (resolvedSize == null || resolvedSize.trim().isEmpty()) {
                resolvedSize = "Standard";
            }

            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getUnitPrice());
            ps.setString(5, resolvedSize);
            status = ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return status;
    }

    // =========================================
    // GET USER ORDERS
    // =========================================
    @Override
    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id=? ORDER BY order_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs, true));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return orders;
    }

    // =========================================
    // GET ORDER ITEMS
    // =========================================
    @Override
    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.product_id, oi.quantity, oi.unit_price, oi.size_label, "
                   + "p.product_id AS p_product_id, p.product_name AS p_product_name, p.brand AS p_brand, "
                   + "p.price AS p_price, p.image_url AS p_image_url "
                   + "FROM order_items oi JOIN products p ON oi.product_id = p.product_id WHERE oi.order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("p_product_id"));
                    product.setProductName(rs.getString("p_product_name"));
                    product.setBrand(rs.getString("p_brand"));
                    product.setImageUrl(rs.getString("p_image_url"));
                    product.setPrice(rs.getDouble("p_price"));

                    OrderItem item = new OrderItem();
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setSizeLabel(rs.getString("size_label"));
                    item.setProduct(product);

                    items.add(item);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return items;
    }

    // =========================================
    // GET SINGLE ORDER
    // =========================================
    @Override
    public Order getOrderById(int orderId) {
        Order order = null;
        String sql = "SELECT * FROM orders WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    order = mapOrder(rs, true);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return order;
    }

    // =========================================
    // GET ALL ORDERS
    // =========================================
    @Override
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs, false));
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return orders;
    }

    // =========================================
    // UPDATE ORDER STATUS
    // =========================================
    @Override
    public boolean updateOrderStatus(int orderId, String status) {
        boolean updated = false;
        String sql = "UPDATE orders SET order_status=? WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            updated = ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return updated;
    }

    // =========================================
    // CANCEL ORDER
    // =========================================
    @Override
    public boolean cancelOrder(int orderId) {
        boolean status = false;
        String sql = "UPDATE orders SET order_status='CANCELLED' WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            status = ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return status;
    }

    @Override
    public boolean isPaymentIdProcessed(String paymentId) {
        if (paymentId == null || paymentId.isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM orders WHERE razorpay_payment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public int placeOrderWithItems(Order order, List<OrderItem> items) throws Exception {
        int orderId = 0;
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // 1. Create the Order
            String orderSql = "INSERT INTO orders (user_id, total_amount, payment_method, order_status, delivery_address, subtotal, coupon_code, coupon_discount, delivery_fee, final_amount, payment_gateway, payment_status, razorpay_order_id, razorpay_payment_id, razorpay_signature, transaction_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psOrder = con.prepareStatement(orderSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setInt(1, order.getUserId());
                psOrder.setDouble(2, order.getTotalAmount());
                psOrder.setString(3, order.getPaymentMethod());
                psOrder.setString(4, order.getOrderStatus());
                psOrder.setString(5, order.getDeliveryAddress());
                psOrder.setDouble(6, order.getSubtotal());
                psOrder.setString(7, order.getCouponCode());
                psOrder.setDouble(8, order.getCouponDiscount());
                psOrder.setDouble(9, order.getDeliveryFee());
                psOrder.setDouble(10, order.getFinalAmount());
                psOrder.setString(11, order.getPaymentGateway() != null ? order.getPaymentGateway() : "COD");
                psOrder.setString(12, order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING");
                psOrder.setString(13, order.getRazorpayOrderId());
                psOrder.setString(14, order.getRazorpayPaymentId());
                psOrder.setString(15, order.getRazorpaySignature());
                psOrder.setTimestamp(16, order.getTransactionTime());

                int rows = psOrder.executeUpdate();
                if (rows > 0) {
                    try (ResultSet rs = psOrder.getGeneratedKeys()) {
                        if (rs.next()) {
                            orderId = rs.getInt(1);
                        }
                    }
                }
            }

            if (orderId <= 0) {
                throw new java.sql.SQLException("Creating order failed, no ID obtained.");
            }

            // 2. Add Order Items and Update Stock and Log History
            String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price, size_label) VALUES (?, ?, ?, ?, ?)";
            String getStockSql = "SELECT stock_quantity FROM product_sizes WHERE product_id=? AND size_label=? FOR UPDATE";
            String updateStockSql = "UPDATE product_sizes SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND size_label = ? AND stock_quantity >= ?";
            String historySql = "INSERT INTO inventory_history (product_id, size_label, old_qty, new_qty, action_by, adjustment_type, remarks) VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement psItem = con.prepareStatement(itemSql);
                 PreparedStatement psGetStock = con.prepareStatement(getStockSql);
                 PreparedStatement psUpdateStock = con.prepareStatement(updateStockSql);
                 PreparedStatement psHistory = con.prepareStatement(historySql)) {

                for (OrderItem item : items) {
                    String resolvedSize = item.getSizeLabel();
                    if (resolvedSize == null || resolvedSize.trim().isEmpty()) {
                        String q = "SELECT size_label FROM product_sizes WHERE product_id=? ORDER BY product_size_id LIMIT 1";
                        try (PreparedStatement psDefault = con.prepareStatement(q)) {
                            psDefault.setInt(1, item.getProductId());
                            try (ResultSet rsDefault = psDefault.executeQuery()) {
                                if (rsDefault.next()) {
                                    resolvedSize = rsDefault.getString("size_label");
                                }
                            }
                        }
                    }
                    if (resolvedSize == null || resolvedSize.trim().isEmpty()) {
                        resolvedSize = "Standard";
                    }

                    // a. Retrieve old stock
                    int oldStock = 0;
                    psGetStock.setInt(1, item.getProductId());
                    psGetStock.setString(2, resolvedSize);
                    try (ResultSet rs = psGetStock.executeQuery()) {
                        if (rs.next()) {
                            oldStock = rs.getInt("stock_quantity");
                        } else {
                            throw new java.sql.SQLException("No size configuration found for Product ID " + item.getProductId() + " and Size " + resolvedSize);
                        }
                    }

                    // b. Validate stock is sufficient
                    if (oldStock < item.getQuantity()) {
                        throw new java.sql.SQLException("INSUFFICIENT_STOCK");
                    }

                    // c. Decrement stock
                    psUpdateStock.setInt(1, item.getQuantity());
                    psUpdateStock.setInt(2, item.getProductId());
                    psUpdateStock.setString(3, resolvedSize);
                    psUpdateStock.setInt(4, item.getQuantity());
                    int updatedRows = psUpdateStock.executeUpdate();
                    if (updatedRows == 0) {
                        throw new java.sql.SQLException("INSUFFICIENT_STOCK");
                    }

                    int newStock = oldStock - item.getQuantity();

                    // d. Log History
                    psHistory.setInt(1, item.getProductId());
                    psHistory.setString(2, resolvedSize);
                    psHistory.setInt(3, oldStock);
                    psHistory.setInt(4, newStock);
                    psHistory.setString(5, "Customer Order");
                    psHistory.setString(6, "ORDER_PLACEMENT");
                    psHistory.setString(7, "Order Placement (Order ID: " + orderId + ")");
                    psHistory.executeUpdate();

                    // e. Save Order Item
                    psItem.setInt(1, orderId);
                    psItem.setInt(2, item.getProductId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.setDouble(4, item.getUnitPrice());
                    psItem.setString(5, resolvedSize);
                    psItem.executeUpdate();
                }
            }

            con.commit();
        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception ignored) {}
            }
            throw e;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {}
            }
        }
        return orderId;
    }
}
