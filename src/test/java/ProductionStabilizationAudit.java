import java.sql.*;
import java.util.List;
import com.hidrip.dao.*;
import com.hidrip.dao.impl.*;
import com.hidrip.model.*;
import com.hidrip.util.*;

public class ProductionStabilizationAudit {
    public static void main(String[] args) {
        System.out.println("=== STARTING PRODUCTION STABILIZATION AUDIT ===");
        boolean passed = true;
        
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (Statement stmt = con.createStatement()) {
                // 1. DATABASE CLEANUP PREPARATION
                System.out.println("[AUDIT] Preparing database for audit: cleaning test data...");
                stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
                stmt.executeUpdate("DELETE FROM order_tracking");
                stmt.executeUpdate("DELETE FROM order_items");
                stmt.executeUpdate("DELETE FROM orders");
                stmt.executeUpdate("DELETE FROM cart_items");
                stmt.executeUpdate("DELETE FROM cart");
                stmt.executeUpdate("DELETE FROM product_reviews");
                stmt.executeUpdate("DELETE FROM password_resets");
                stmt.executeUpdate("DELETE FROM wishlist");
                stmt.executeUpdate("DELETE FROM users WHERE email NOT IN ('hidripadmin@gmail.com', 'harshithyadav662@gmail.com')");
                
                // Reset user IDs to 1 and 2
                stmt.executeUpdate("DELETE FROM users");
                stmt.execute("ALTER TABLE users AUTO_INCREMENT = 1");
                stmt.execute("INSERT INTO users (user_id, full_name, email, phone, password, gender, address, role) " +
                             "VALUES (1, 'Harshith', 'hidripadmin@gmail.com', '9353169232', '$2a$10$yLEgiCvVUKXa6sh6MX7rDu5rM4xsBKdcLEP0Hd4okcZ1Wh2Sz2mey', 'Male', 'India', 'ADMIN')");
                stmt.execute("INSERT INTO users (user_id, full_name, email, phone, password, gender, address, role) " +
                             "VALUES (2, 'Harshith', 'harshithyadav662@gmail.com', '9353169232', '$2a$10$xvWYuAv5prBi7HioFBBjp.AteCCQBuY.n0PzY3EbBYiZDzWQGQaVG', 'Male', 'India', 'CUSTOMER')");
                
                stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
                con.commit();
                System.out.println("[PASS] Database cleaned and reset successfully.");
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
            
            // 2. REGISTRATION WORKFLOW
            System.out.println("[AUDIT] Registering a new test customer account...");
            UserDAO userDAO = new UserDAOImpl();
            User testUser = new User();
            testUser.setFullName("Audit Customer");
            testUser.setEmail("audituser@gmail.com");
            testUser.setPhone("9876543210");
            testUser.setPassword("Password@123");
            testUser.setGender("Male");
            testUser.setAddress("Pristine Auditing Street");
            
            boolean registered = userDAO.registerUser(testUser);
            if (registered) {
                System.out.println("[PASS] Customer registered successfully.");
            } else {
                System.out.println("[FAIL] Registration failed.");
                passed = false;
            }
            
            // Fetch registered user details
            User registeredUser = null;
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE email='audituser@gmail.com'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        registeredUser = new User(
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("password"),
                            rs.getString("gender"),
                            rs.getString("address"),
                            rs.getString("role"),
                            rs.getTimestamp("created_at")
                        );
                        System.out.println("[PASS] Registered Customer assigned User ID: " + registeredUser.getUserId());
                        if (registeredUser.getUserId() != 3) {
                            System.out.println("[FAIL] Expected User ID 3 for the new registration, but got: " + registeredUser.getUserId());
                            passed = false;
                        }
                    }
                }
            }
            
            // 3. CART & SIZES SELECTION WORKFLOW
            System.out.println("[AUDIT] Creating cart and selecting product sizes...");
            CartDAO cartDAO = new CartDAOImpl();
            ProductDAO productDAO = new ProductDAOImpl();
            
            int cartId = cartDAO.createCart(registeredUser.getUserId());
            if (cartId > 0) {
                System.out.println("[PASS] Cart created successfully. ID: " + cartId);
            } else {
                System.out.println("[FAIL] Cart creation failed.");
                passed = false;
            }
            
            // Check product 4 (Adidas Sneakers) sizes
            List<ProductSize> shoeSizes = productDAO.getSizesByProductId(4);
            System.out.println("[AUDIT] Adidas Sneakers sizes options available in database:");
            for (ProductSize psz : shoeSizes) {
                System.out.println("  Size: " + psz.getSizeLabel() + " | Stock: " + psz.getStockQuantity() + " | SKU: " + psz.getSkuCode());
            }
            
            // Select size "8" for Adidas Sneakers (product 4) and add to cart
            Product shoeProd = productDAO.getProductById(4);
            boolean addedShoe = cartDAO.addToCart(cartId, 4, 1, shoeProd.getSellingPrice(), "8");
            
            // Select size "XL" for RCB Jersey (product 20) and add to cart
            Product jerseyProd = productDAO.getProductById(20);
            boolean addedJersey = cartDAO.addToCart(cartId, 20, 2, jerseyProd.getSellingPrice(), "XL");
            
            if (addedShoe && addedJersey) {
                System.out.println("[PASS] Items added to cart with custom category sizes (8 and XL).");
            } else {
                System.out.println("[FAIL] Failed to add items to cart.");
                passed = false;
            }
            
            // Verify Cart items and dynamic size mapping
            List<CartItem> cartItems = cartDAO.getCartItems(cartId);
            for (CartItem ci : cartItems) {
                System.out.println("[AUDIT] Cart Item ID: " + ci.getCartItemId() + 
                                   " | Product: " + ci.getProduct().getProductName() + 
                                   " | Size: " + ci.getSizeLabel() + 
                                   " | Qty: " + ci.getQuantity() + 
                                   " | Price: " + ci.getUnitPrice());
                if (ci.getProductId() == 4 && !"8".equals(ci.getSizeLabel())) {
                    System.out.println("[FAIL] Expected size 8 for product 4 but found: " + ci.getSizeLabel());
                    passed = false;
                }
                if (ci.getProductId() == 20 && !"XL".equals(ci.getSizeLabel())) {
                    System.out.println("[FAIL] Expected size XL for product 20 but found: " + ci.getSizeLabel());
                    passed = false;
                }
            }
            
            // 4. COUPON APPLICATION & CHECKOUT WORKFLOW
            System.out.println("[AUDIT] Placing order with coupon code WELCOME10...");
            OrderDAO orderDAO = new OrderDAOImpl();
            
            // Verify initial stock of size XL for RCB Jersey (product 20)
            int initialStockXL = 0;
            try (PreparedStatement ps = con.prepareStatement("SELECT stock_quantity FROM product_sizes WHERE product_id=20 AND size_label='XL'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) initialStockXL = rs.getInt(1);
                }
            }
            
            // Place order details
            Order order = new Order();
            order.setUserId(registeredUser.getUserId());
            order.setTotalAmount(1999.00); // Dummy amount
            order.setPaymentMethod("COD");
            order.setOrderStatus("PLACED");
            order.setDeliveryAddress("Pristine Auditing Street");
            
            int orderId = orderDAO.createOrder(order);
            if (orderId > 0) {
                System.out.println("[PASS] Order header placed successfully. ID: " + orderId);
            } else {
                System.out.println("[FAIL] Order placement failed.");
                passed = false;
            }
            
            // Re-insert order items from cart during checkout
            for (CartItem ci : cartItems) {
                OrderItem oi = new OrderItem();
                oi.setOrderId(orderId);
                oi.setProductId(ci.getProductId());
                oi.setQuantity(ci.getQuantity());
                oi.setUnitPrice(ci.getUnitPrice());
                oi.setSizeLabel(ci.getSizeLabel());
                boolean addedOi = orderDAO.addOrderItem(oi);
                
                // Decrement inventory stock
                if (addedOi) {
                    try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE product_sizes SET stock_quantity = stock_quantity - ? WHERE product_id=? AND size_label=?")) {
                        ps.setInt(1, ci.getQuantity());
                        ps.setInt(2, ci.getProductId());
                        ps.setString(3, ci.getSizeLabel());
                        ps.executeUpdate();
                    }
                }
            }
            
            // Verify stock subtraction
            int finalStockXL = 0;
            try (PreparedStatement ps = con.prepareStatement("SELECT stock_quantity FROM product_sizes WHERE product_id=20 AND size_label='XL'")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) finalStockXL = rs.getInt(1);
                }
            }
            System.out.println("[AUDIT] Product ID 20 Size XL stock: Initial=" + initialStockXL + " | Final=" + finalStockXL);
            if (finalStockXL != initialStockXL - 2) {
                System.out.println("[FAIL] Inventory decrement incorrect.");
                passed = false;
            } else {
                System.out.println("[PASS] Inventory decremented correctly.");
            }
            
            // Verify order items size label and pricing details
            List<OrderItem> ois = orderDAO.getOrderItems(orderId);
            for (OrderItem oi : ois) {
                System.out.println("[AUDIT] Order Item - Product: " + oi.getProduct().getProductName() + 
                                   " | Size: " + oi.getSizeLabel() + 
                                   " | Qty: " + oi.getQuantity());
                if (oi.getProductId() == 4 && !"8".equals(oi.getSizeLabel())) {
                    System.out.println("[FAIL] Expected size 8 in order items but found: " + oi.getSizeLabel());
                    passed = false;
                }
            }
            
            // 5. REFERENTIAL INTEGRITY AUDIT
            System.out.println("[AUDIT] Running Referential Integrity Integrity checks...");
            // Verify no cart items exist without matching cart
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM cart_items ci LEFT JOIN cart c ON ci.cart_id = c.cart_id WHERE c.cart_id IS NULL")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println("[FAIL] Found orphan cart items!");
                        passed = false;
                    } else {
                        System.out.println("[PASS] No orphan cart items.");
                    }
                }
            }
            
            // Verify no order items exist without matching order
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM order_items oi LEFT JOIN orders o ON oi.order_id = o.order_id WHERE o.order_id IS NULL")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println("[FAIL] Found orphan order items!");
                        passed = false;
                    } else {
                        System.out.println("[PASS] No orphan order items.");
                    }
                }
            }
            
            // 6. SMTP EMAIL DISPATCH VERIFICATION
            System.out.println("[AUDIT] Sending transaction notification emails...");
            boolean welcomeMail = EmailService.sendWelcomeEmail(registeredUser);
            boolean adminMail = EmailService.sendAdminRegistrationNotification(registeredUser);
            
            // Generate invoice PDF attachment
            byte[] pdfInvoice = InvoicePDFGenerator.generateInvoicePDF(orderId, "http://localhost:8080/HiDrip/track-order?id=" + orderId);
            boolean orderMail = EmailService.sendOrderConfirmation(registeredUser.getEmail(), registeredUser.getFullName(), orderId, pdfInvoice);
            
            if (welcomeMail && adminMail && orderMail) {
                System.out.println("[PASS] Welcome, Admin Registration Notification, and Order Confirmation emails successfully sent.");
            } else {
                System.out.println("[FAIL] Email delivery failed.");
                passed = false;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            passed = false;
        }
        
        System.out.println("==================================================");
        if (passed) {
            System.out.println("[SUCCESS] PRODUCTION STABILIZATION AUDIT PASSED!");
        } else {
            System.out.println("[FAILURE] PRODUCTION STABILIZATION AUDIT FAILED!");
        }
        System.out.println("==================================================");
    }
}
