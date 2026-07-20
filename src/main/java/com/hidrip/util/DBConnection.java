package com.hidrip.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {

    private static final Properties props = new Properties();
    private static final java.util.logging.Logger logger = LoggerUtil.getLogger(DBConnection.class);

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Self-healing database initialization:
                // Auto-create product_reviews table if it does not exist.
                try (Connection con = getConnection();
                     java.sql.Statement stmt = con.createStatement()) {
                    String sql = "CREATE TABLE IF NOT EXISTS product_reviews (\n" +
                                 "    review_id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                                 "    product_id INT NOT NULL,\n" +
                                 "    user_id INT NOT NULL,\n" +
                                 "    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),\n" +
                                 "    review_title VARCHAR(150) NOT NULL,\n" +
                                 "    review_text TEXT NOT NULL,\n" +
                                 "    is_active TINYINT(1) DEFAULT 1,\n" +
                                 "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\n" +
                                 "    updated_at TIMESTAMP NULL DEFAULT NULL,\n" +
                                 "    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,\n" +
                                 "    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,\n" +
                                 "    UNIQUE KEY unique_user_product_review (user_id, product_id)\n" +
                                 ");";
                    stmt.execute(sql);
                    logger.info("Table product_reviews initialized successfully!");

                    // Auto-create coupon_codes table if it does not exist.
                    String sqlCoupon = "CREATE TABLE IF NOT EXISTS coupon_codes (\n" +
                                       "    coupon_id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                                       "    coupon_code VARCHAR(50) UNIQUE NOT NULL,\n" +
                                       "    coupon_name VARCHAR(100) NOT NULL,\n" +
                                       "    description TEXT,\n" +
                                       "    discount_type VARCHAR(20) NOT NULL,\n" +
                                       "    discount_value DECIMAL(10,2) NOT NULL,\n" +
                                       "    minimum_order_amount DECIMAL(10,2) DEFAULT 0.00,\n" +
                                       "    maximum_discount DECIMAL(10,2) DEFAULT NULL,\n" +
                                       "    start_date DATE,\n" +
                                       "    expiry_date DATE,\n" +
                                       "    usage_limit INT DEFAULT NULL,\n" +
                                       "    used_count INT DEFAULT 0,\n" +
                                       "    is_active TINYINT DEFAULT 1,\n" +
                                       "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\n" +
                                       "    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP\n" +
                                       ");";
                    stmt.execute(sqlCoupon);

                    // Create indexes on: coupon_code, expiry_date, is_active.
                    try {
                        stmt.execute("CREATE INDEX idx_coupon_code ON coupon_codes (coupon_code);");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("CREATE INDEX idx_expiry_date ON coupon_codes (expiry_date);");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("CREATE INDEX idx_is_active ON coupon_codes (is_active);");
                    } catch (Exception ignored) {}

                    // Insert default coupons if missing: WELCOME10, FESTIVE20, FREESHIP
                    String insertDefaults = "INSERT INTO coupon_codes (coupon_code, coupon_name, description, discount_type, discount_value, minimum_order_amount, maximum_discount, start_date, expiry_date, usage_limit, used_count, is_active) " +
                                            "SELECT * FROM ( " +
                                            "  SELECT 'WELCOME10' AS c, '10% OFF' AS n, 'Get 10% off on orders above 999' AS d, 'PERCENTAGE' AS dt, 10.00 AS dv, 999.00 AS mo, 500.00 AS md, CURDATE() AS sd, DATE_ADD(CURDATE(), INTERVAL 1 YEAR) AS ed, 1000 AS ul, 0 AS uc, 1 AS ia UNION ALL " +
                                            "  SELECT 'FESTIVE20', '20% OFF', 'Get 20% off on orders above 2999', 'PERCENTAGE', 20.00, 2999.00, 1000.00, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR), 1000, 0, 1 UNION ALL " +
                                            "  SELECT 'FREESHIP', '₹100 OFF', 'Get flat 100 off on orders above 499', 'FLAT', 100.00, 499.00, 100.00, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR), 1000, 0, 1 " +
                                            ") tmp " +
                                            "WHERE NOT EXISTS ( " +
                                            "  SELECT 1 FROM coupon_codes WHERE coupon_code = tmp.c " +
                                            ");";
                    stmt.execute(insertDefaults);
                    logger.info("Table coupon_codes and default coupons initialized successfully!");

                    // Auto-create order_tracking table if it does not exist.
                    String sqlTracking = "CREATE TABLE IF NOT EXISTS order_tracking (\n" +
                                         "    tracking_id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                                         "    order_id INT NOT NULL,\n" +
                                         "    status VARCHAR(50) NOT NULL,\n" +
                                         "    location VARCHAR(255),\n" +
                                         "    description TEXT,\n" +
                                         "    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\n" +
                                         "    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE\n" +
                                         ");";
                    stmt.execute(sqlTracking);

                    // Auto-create password_resets table if it does not exist.
                    String sqlResets = "CREATE TABLE IF NOT EXISTS password_resets (\n" +
                                       "    reset_id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                                       "    user_id INT NOT NULL,\n" +
                                       "    token VARCHAR(100) UNIQUE NOT NULL,\n" +
                                       "    expiry_time TIMESTAMP NOT NULL,\n" +
                                       "    used TINYINT DEFAULT 0,\n" +
                                       "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\n" +
                                       "    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE\n" +
                                       ");";
                    stmt.execute(sqlResets);

                    // Add tracking columns to orders if not exist.
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN tracking_number VARCHAR(50) DEFAULT NULL;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN courier_partner VARCHAR(50) DEFAULT NULL;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN estimated_delivery_date DATE DEFAULT NULL;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN warehouse VARCHAR(100) DEFAULT 'Bangalore Fulfillment Center';");
                    } catch (Exception ignored) {}

                    // Add pricing columns to orders if not exist.
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN subtotal DECIMAL(10,2) DEFAULT 0.00;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN coupon_code VARCHAR(50) DEFAULT NULL;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN coupon_discount DECIMAL(10,2) DEFAULT 0.00;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN delivery_fee DECIMAL(10,2) DEFAULT 0.00;");
                    } catch (Exception ignored) {}
                    try {
                        stmt.execute("ALTER TABLE orders ADD COLUMN final_amount DECIMAL(10,2) DEFAULT 0.00;");
                    } catch (Exception ignored) {}

                    // Phase 6.2 - Inventory History table auto-creation
                    String sqlInventoryHistory = "CREATE TABLE IF NOT EXISTS inventory_history (\n" +
                                                 "    history_id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                                                 "    product_id INT NOT NULL,\n" +
                                                 "    size_label VARCHAR(50) NOT NULL,\n" +
                                                 "    old_qty INT NOT NULL,\n" +
                                                 "    new_qty INT NOT NULL,\n" +
                                                 "    action_by VARCHAR(150) NOT NULL,\n" +
                                                 "    adjustment_type VARCHAR(50) NOT NULL,\n" +
                                                 "    remarks VARCHAR(255),\n" +
                                                 "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,\n" +
                                                 "    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE\n" +
                                                 ");";
                    stmt.execute(sqlInventoryHistory);

                    // Add version column to product_sizes if not exists (for optimistic locking)
                    try {
                        stmt.execute("ALTER TABLE product_sizes ADD COLUMN version INT DEFAULT 0;");
                    } catch (Exception ignored) {}

                    logger.info("Order tracking table, resets table, order columns, and inventory history initialized successfully!");
                }
            } else {
                logger.warning("db.properties not found!");
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
    }

    public static Connection getConnection() {
        Connection con = null;
        try {
            con = DriverManager.getConnection(
                props.getProperty("db.url", "jdbc:mysql://localhost:3306/hidrip"),
                props.getProperty("db.user", "root"),
                props.getProperty("db.password", "")
            );
            logger.info("Database Connected Successfully");
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return con;
    }
}
