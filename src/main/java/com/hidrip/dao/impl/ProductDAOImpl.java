package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

import com.hidrip.dao.ProductDAO;
import com.hidrip.model.Product;
import com.hidrip.model.ProductSize;
import com.hidrip.model.InventoryHistory;
import com.hidrip.util.DBConnection;

public class ProductDAOImpl implements ProductDAO {
    private static final java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(ProductDAOImpl.class);

    /* =========================================
       ADD PRODUCT
    ========================================= */

    @Override
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products(category_id, product_name, description, brand, price, discount_percent, image_url, is_active)"
                   + " VALUES(?,?,?,?,?,?,?,?)";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int productId = 0;
            try (PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, product.getCategoryId());
                ps.setString(2, product.getProductName());
                ps.setString(3, product.getDescription());
                ps.setString(4, product.getBrand());
                ps.setDouble(5, product.getPrice());
                ps.setDouble(6, product.getDiscountPercent());
                ps.setString(7, product.getImageUrl());
                ps.setInt(8, product.getIsActive());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            productId = generatedKeys.getInt(1);
                            product.setProductId(productId);
                        }
                    }
                }
            }

            if (productId <= 0) {
                con.rollback();
                return false;
            }

            // Generate and Insert Default Size Records
            String[] defaultSizes = getDefaultSizes(product.getProductName(), product.getCategoryId());
            String insertSizeSql = "INSERT INTO product_sizes (product_id, size_label, stock_quantity, sku_code, is_available) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psInsert = con.prepareStatement(insertSizeSql)) {
                for (String sizeLabel : defaultSizes) {
                    psInsert.setInt(1, productId);
                    psInsert.setString(2, sizeLabel);
                    psInsert.setInt(3, 0); // Default stock = 0
                    psInsert.setString(4, "SKU-" + productId + "-" + sizeLabel.replaceAll("\\s+", "").toUpperCase());
                    psInsert.setBoolean(5, true); // available by default
                    psInsert.addBatch();
                }
                psInsert.executeBatch();
            }

            con.commit();

            // Log initialization to inventory history
            logInventoryChange(productId, "All", 0, 0, "System Initialization", "INITIAL_STOCK", "Initialized default sizes on product creation");
            return true;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
            if (con != null) {
                try { con.rollback(); } catch (Exception ignored) {}
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {}
            }
        }
        return false;
    }



    /* =========================================
       GET ALL PRODUCTS
    ========================================= */

    @Override
    public List<Product> getAllProducts() {

        List<Product> products =
                new ArrayList<>();

        String sql =
        		"SELECT * FROM products "
        		+ "ORDER BY product_id DESC";

        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql);

            ResultSet rs =
            ps.executeQuery()) {

            while(rs.next()) {

                products.add(
                        mapProduct(rs));
            }

        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        

        return products;
    }



    /* =========================================
       GET PRODUCT BY ID
    ========================================= */

    @Override
    public Product getProductById(int productId) {

        Product product = null;

        String sql =
        "SELECT * FROM products WHERE product_id=?";

        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            ResultSet rs =
            ps.executeQuery();

            if(rs.next()) {

                product = new Product();

                product.setProductId(
                        rs.getInt("product_id"));

                product.setCategoryId(
                        rs.getInt("category_id"));

                product.setProductName(
                        rs.getString("product_name"));

                product.setDescription(
                        rs.getString("description"));

                product.setBrand(
                        rs.getString("brand"));

                product.setPrice(
                        rs.getDouble("price"));

                product.setDiscountPercent(
                        rs.getDouble("discount_percent"));

                product.setImageUrl(
                        rs.getString("image_url"));

                product.setIsActive(
                        rs.getInt("is_active"));
            }

        } catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return product;
    }

    /* =========================================
       GET PRODUCTS BY CATEGORY
    ========================================= */

    @Override
    public List<Product> getProductsByCategory(
            int categoryId) {

        List<Product> products =
                new ArrayList<>();

        String sql =
        		"SELECT * FROM products "
        		+ "WHERE category_id=? "
        		+ "AND is_active=1";

        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql)) {

            ps.setInt(1,
                    categoryId);

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                products.add(
                        mapProduct(rs));
            }

        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return products;
    }



    /* =========================================
       SEARCH PRODUCTS
    ========================================= */

    @Override
    public List<Product> searchProducts(
            String keyword) {

        List<Product> products =
                new ArrayList<>();
        
        if(keyword == null){

            keyword = "";
        }

        String sql =
        		"SELECT * FROM products "
        		+ "WHERE is_active=1 "
        		+ "AND (product_name LIKE ? "
        		+ "OR brand LIKE ? "
        		+ "OR description LIKE ?)";

        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql)) {

            String search =
                    "%" + keyword + "%";

            ps.setString(1,
                    search);

            ps.setString(2,
                    search);

            ps.setString(3,
                    search);

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                products.add(
                        mapProduct(rs));
            }

        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return products;
    }



    /* =========================================
       FILTER PRODUCTS
    ========================================= */

    @Override
    public List<Product> filterProducts(
            String category,
            String brand) {

        List<Product> products =
                new ArrayList<>();

        String sql =
        		"SELECT * FROM products "
        		+ "WHERE is_active=1 "
        		+ "AND category_id LIKE ? "
        		+ "AND brand LIKE ?";
        
        
        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql)) {
        	
        	ps.setString(1,
        	        "%" + category + "%");

            ps.setString(2,
                    "%" + brand + "%");

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                products.add(
                        mapProduct(rs));
            }

        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return products;
    }



    /* =========================================
       UPDATE PRODUCT
    ========================================= */

    @Override
    public boolean updateProduct(Product product) {

        boolean status = false;

        String sql =
        "UPDATE products SET "
        + "category_id=?, "
        + "product_name=?, "
        + "description=?, "
        + "brand=?, "
        + "price=?, "
        + "discount_percent=?, "
        + "image_url=?, "
        + "is_active=? "
        + "WHERE product_id=?";

        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql)) {

            ps.setInt(1,
                    product.getCategoryId());

            ps.setString(2,
                    product.getProductName());

            ps.setString(3,
                    product.getDescription());

            ps.setString(4,
                    product.getBrand());

            ps.setDouble(5,
                    product.getPrice());

            ps.setDouble(6,
                    product.getDiscountPercent());

            ps.setString(7,
                    product.getImageUrl());

            ps.setInt(8,
                    product.getIsActive());

            ps.setInt(9,
                    product.getProductId());

            status =
            ps.executeUpdate() > 0;
        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return status;
    }
    

    /* =========================================
    DELETE PRODUCT
 ========================================= */

    @Override
    public boolean deleteProduct(
            int productId) {

        logger.info("DELETE METHOD CALLED");

        boolean status = false;

        String deleteCartItems =
        "DELETE FROM cart_items "
        + "WHERE product_id=?";

        String deleteWishlist =
        "DELETE FROM wishlist "
        + "WHERE product_id=?";

        String deleteOrderItems =
        "DELETE FROM order_items "
        + "WHERE product_id=?";

        String deleteProductSizes =
        "DELETE FROM product_sizes "
        + "WHERE product_id=?";

        String deleteProduct =
        "DELETE FROM products "
        + "WHERE product_id=?";

        Connection con = null;

        try {

            con =
            DBConnection.getConnection();

            // =========================================
            // START TRANSACTION
            // =========================================

            con.setAutoCommit(false);




            // =========================================
            // DELETE CART ITEMS
            // =========================================

            PreparedStatement ps1 =
            con.prepareStatement(
                    deleteCartItems);

            ps1.setInt(1,
                    productId);

            ps1.executeUpdate();




            // =========================================
            // DELETE WISHLIST
            // =========================================

            PreparedStatement ps2 =
            con.prepareStatement(
                    deleteWishlist);

            ps2.setInt(1,
                    productId);

            ps2.executeUpdate();




            // =========================================
            // DELETE ORDER ITEMS
            // =========================================

            PreparedStatement ps3 =
            con.prepareStatement(
                    deleteOrderItems);

            ps3.setInt(1,
                    productId);

            ps3.executeUpdate();




            // =========================================
            // DELETE PRODUCT SIZES
            // =========================================

            PreparedStatement ps4 =
            con.prepareStatement(
                    deleteProductSizes);

            ps4.setInt(1,
                    productId);

            ps4.executeUpdate();




            // =========================================
            // DELETE PRODUCT
            // =========================================

            PreparedStatement ps5 =
            con.prepareStatement(
                    deleteProduct);

            ps5.setInt(1,
                    productId);

            status =
            ps5.executeUpdate() > 0;




            // =========================================
            // COMMIT TRANSACTION
            // =========================================

            con.commit();

        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);

            try {

                if(con != null){

                    con.rollback();
                }

            } catch(Exception ex){

                java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", ex);
            }
        }

        finally {

            try {

                if(con != null){

                    con.close();
                }

            } catch(Exception e){

                java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
            }
        }

        return status;
    }

    /* =========================================
       GET PRODUCT SIZES
    ========================================= */

    @Override
    public List<ProductSize> getSizesByProductId(
            int productId) {

        List<ProductSize> sizes =
                new ArrayList<>();

        String sql =
                "SELECT * FROM product_sizes " +
                "WHERE product_id=?";

        try(Connection con =
                DBConnection.getConnection();

            PreparedStatement ps =
            con.prepareStatement(sql)) {

            ps.setInt(1,
                    productId);

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                ProductSize size =
                        new ProductSize();

                size.setProductSizeId(
                        rs.getInt(
                                "product_size_id"));

                size.setProductId(
                        rs.getInt(
                                "product_id"));

                size.setSizeLabel(
                        rs.getString(
                                "size_label"));

                size.setStockQuantity(
                        rs.getInt(
                                "stock_quantity"));

                size.setSkuCode(
                        rs.getString(
                                "sku_code"));

                size.setAvailable(
                        rs.getBoolean(
                                "is_available"));

                sizes.add(size);
            }

        }

        catch(Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return sizes;
    }



    /* =========================================
       MAP PRODUCT
    ========================================= */

    private Product mapProduct(ResultSet rs)
            throws Exception {

        Product product =
                new Product();

        product.setProductId(
                rs.getInt(
                        "product_id"));

        product.setCategoryId(
                rs.getInt(
                        "category_id"));

        product.setProductName(
                rs.getString(
                        "product_name"));

        product.setDescription(
                rs.getString(
                        "description"));

        product.setBrand(
                rs.getString(
                        "brand"));

        product.setPrice(
                rs.getDouble(
                        "price"));

        product.setDiscountPercent(
                rs.getDouble(
                        "discount_percent"));

        product.setImageUrl(
                rs.getString(
                        "image_url"));

        product.setIsActive(rs.getInt("is_active"));
        
        return product;
    }

    /* ==========================================================================
       ENTERPRISE PRODUCT DISCOVERY & SEARCH IMPLEMENTATIONS
       ========================================================================== */

    @Override
    public List<Product> getDiscoveredProducts(String searchKeyword, Integer categoryId, String brand, String size, 
                                               Double minPrice, Double maxPrice, Double minDiscount, Double minRating, 
                                               Boolean inStockOnly, Boolean newArrivalsOnly, String sortBy, int limit, int offset) {
        List<Product> products = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT DISTINCT p.* FROM products p ");
        
        // Dynamic Joins
        if (size != null && !size.trim().isEmpty()) {
            sql.append("JOIN product_sizes psz ON p.product_id = psz.product_id ");
        }
        if (minRating != null && minRating > 0) {
            sql.append("LEFT JOIN (SELECT product_id, AVG(rating) AS avg_rating FROM product_reviews WHERE is_active = 1 GROUP BY product_id) prv ON p.product_id = prv.product_id ");
        }
        if (inStockOnly != null && inStockOnly) {
            sql.append("LEFT JOIN (SELECT product_id, SUM(stock_quantity) AS total_stock FROM product_sizes GROUP BY product_id) pstk ON p.product_id = pstk.product_id ");
        }
        if ("bestSelling".equalsIgnoreCase(sortBy)) {
            sql.append("LEFT JOIN (SELECT product_id, SUM(quantity) AS total_sold FROM order_items GROUP BY product_id) oitem ON p.product_id = oitem.product_id ");
        }
        if ("rating".equalsIgnoreCase(sortBy) && (minRating == null || minRating <= 0)) {
            sql.append("LEFT JOIN (SELECT product_id, AVG(rating) AS avg_rating FROM product_reviews WHERE is_active = 1 GROUP BY product_id) prv ON p.product_id = prv.product_id ");
        }

        // Where Conditions
        List<Object> params = new ArrayList<>();
        sql.append("WHERE p.is_active = 1 ");
        
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            sql.append("AND (p.product_name LIKE ? OR p.brand LIKE ? OR p.description LIKE ? OR EXISTS (SELECT 1 FROM categories c WHERE c.category_id = p.category_id AND c.category_name LIKE ?)) ");
            String kw = "%" + searchKeyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (brand != null && !brand.trim().isEmpty()) {
            sql.append("AND p.brand = ? ");
            params.add(brand.trim());
        }
        if (size != null && !size.trim().isEmpty()) {
            sql.append("AND psz.size_label = ? AND psz.stock_quantity > 0 ");
            params.add(size.trim());
        }
        if (minPrice != null) {
            sql.append("AND (p.price * (1 - p.discount_percent/100.0)) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND (p.price * (1 - p.discount_percent/100.0)) <= ? ");
            params.add(maxPrice);
        }
        if (minDiscount != null && minDiscount > 0) {
            sql.append("AND p.discount_percent >= ? ");
            params.add(minDiscount);
        }
        if (minRating != null && minRating > 0) {
            sql.append("AND COALESCE(prv.avg_rating, 0.0) >= ? ");
            params.add(minRating);
        }
        if (inStockOnly != null && inStockOnly) {
            sql.append("AND COALESCE(pstk.total_stock, 0) > 0 ");
        }
        if (newArrivalsOnly != null && newArrivalsOnly) {
            sql.append("AND p.product_id >= (SELECT COALESCE(MAX(product_id) - 15, 0) FROM products) ");
        }

        // Sorting
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            if ("priceAsc".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY (p.price * (1 - p.discount_percent/100.0)) ASC, p.product_id DESC ");
            } else if ("priceDesc".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY (p.price * (1 - p.discount_percent/100.0)) DESC, p.product_id DESC ");
            } else if ("rating".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY COALESCE(prv.avg_rating, 0.0) DESC, p.product_id DESC ");
            } else if ("bestSelling".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY COALESCE(oitem.total_sold, 0) DESC, p.product_id DESC ");
            } else if ("discount".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY p.discount_percent DESC, p.product_id DESC ");
            } else if ("nameAsc".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY p.product_name ASC, p.product_id DESC ");
            } else if ("nameDesc".equalsIgnoreCase(sortBy)) {
                sql.append("ORDER BY p.product_name DESC, p.product_id DESC ");
            } else {
                sql.append("ORDER BY p.product_id DESC ");
            }
        } else {
            sql.append("ORDER BY p.product_id DESC ");
        }

        // Pagination
        sql.append("LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                } else if (param instanceof Double) {
                    ps.setDouble(i + 1, (Double) param);
                } else if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                } else {
                    ps.setObject(i + 1, param);
                }
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return products;
    }

    @Override
    public int getDiscoveredProductsCount(String searchKeyword, Integer categoryId, String brand, String size, 
                                          Double minPrice, Double maxPrice, Double minDiscount, Double minRating, 
                                          Boolean inStockOnly, Boolean newArrivalsOnly) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(DISTINCT p.product_id) FROM products p ");
        
        // Dynamic Joins
        if (size != null && !size.trim().isEmpty()) {
            sql.append("JOIN product_sizes psz ON p.product_id = psz.product_id ");
        }
        if (minRating != null && minRating > 0) {
            sql.append("LEFT JOIN (SELECT product_id, AVG(rating) AS avg_rating FROM product_reviews WHERE is_active = 1 GROUP BY product_id) prv ON p.product_id = prv.product_id ");
        }
        if (inStockOnly != null && inStockOnly) {
            sql.append("LEFT JOIN (SELECT product_id, SUM(stock_quantity) AS total_stock FROM product_sizes GROUP BY product_id) pstk ON p.product_id = pstk.product_id ");
        }

        // Where Conditions
        List<Object> params = new ArrayList<>();
        sql.append("WHERE p.is_active = 1 ");
        
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            sql.append("AND (p.product_name LIKE ? OR p.brand LIKE ? OR p.description LIKE ? OR EXISTS (SELECT 1 FROM categories c WHERE c.category_id = p.category_id AND c.category_name LIKE ?)) ");
            String kw = "%" + searchKeyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (brand != null && !brand.trim().isEmpty()) {
            sql.append("AND p.brand = ? ");
            params.add(brand.trim());
        }
        if (size != null && !size.trim().isEmpty()) {
            sql.append("AND psz.size_label = ? AND psz.stock_quantity > 0 ");
            params.add(size.trim());
        }
        if (minPrice != null) {
            sql.append("AND (p.price * (1 - p.discount_percent/100.0)) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND (p.price * (1 - p.discount_percent/100.0)) <= ? ");
            params.add(maxPrice);
        }
        if (minDiscount != null && minDiscount > 0) {
            sql.append("AND p.discount_percent >= ? ");
            params.add(minDiscount);
        }
        if (minRating != null && minRating > 0) {
            sql.append("AND COALESCE(prv.avg_rating, 0.0) >= ? ");
            params.add(minRating);
        }
        if (inStockOnly != null && inStockOnly) {
            sql.append("AND COALESCE(pstk.total_stock, 0) > 0 ");
        }
        if (newArrivalsOnly != null && newArrivalsOnly) {
            sql.append("AND p.product_id >= (SELECT COALESCE(MAX(product_id) - 15, 0) FROM products) ");
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                } else if (param instanceof Double) {
                    ps.setDouble(i + 1, (Double) param);
                } else if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                } else {
                    ps.setObject(i + 1, param);
                }
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return 0;
    }

    @Override
    public List<String> getUniqueBrands() {
        List<String> brands = new ArrayList<>();
        String sql = "SELECT DISTINCT brand FROM products WHERE brand IS NOT NULL AND brand != '' AND is_active = 1 ORDER BY brand ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                brands.add(rs.getString("brand"));
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return brands;
    }

    @Override
    public List<Product> getProductsByIds(List<Integer> ids) {
        List<Product> products = new ArrayList<>();
        if (ids == null || ids.isEmpty()) {
            return products;
        }
        StringBuilder sql = new StringBuilder("SELECT * FROM products WHERE is_active = 1 AND product_id IN (");
        for (int i = 0; i < ids.size(); i++) {
            sql.append("?");
            if (i < ids.size() - 1) {
                sql.append(",");
            }
        }
        sql.append(")");
        
        sql.append(" ORDER BY FIELD(product_id, ");
        for (int i = 0; i < ids.size(); i++) {
            sql.append("?");
            if (i < ids.size() - 1) {
                sql.append(",");
            }
        }
        sql.append(")");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            for (Integer id : ids) {
                ps.setInt(paramIndex++, id);
            }
            for (Integer id : ids) {
                ps.setInt(paramIndex++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return products;
    }

    @Override
    public List<Product> getRelatedProducts(int productId, int categoryId, String brand) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, " +
                     "  CASE WHEN p.category_id = ? THEN 1 ELSE 0 END AS same_category, " +
                     "  CASE WHEN p.brand = ? THEN 1 ELSE 0 END AS same_brand, " +
                     "  ABS(p.price - (SELECT price FROM products WHERE product_id = ?)) AS price_diff, " +
                     "  COALESCE(prv.avg_rating, 0.0) AS avg_rating " +
                     "FROM products p " +
                     "LEFT JOIN ( " +
                     "  SELECT product_id, AVG(rating) AS avg_rating " +
                     "  FROM product_reviews " +
                     "  WHERE is_active = 1 " +
                     "  GROUP BY product_id " +
                     ") prv ON p.product_id = prv.product_id " +
                     "WHERE p.product_id <> ? " +
                     "  AND p.is_active = 1 " +
                     "ORDER BY " +
                     "  same_category DESC, " +
                     "  same_brand DESC, " +
                     "  price_diff ASC, " +
                     "  avg_rating DESC " +
                     "LIMIT 8";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ps.setString(2, brand);
            ps.setInt(3, productId);
            ps.setInt(4, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return products;
    }

    @Override
    public List<Product> getCustomersAlsoBought(int productId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, COUNT(oi2.product_id) AS frequency " +
                     "FROM order_items oi1 " +
                     "JOIN order_items oi2 ON oi1.order_id = oi2.order_id " +
                     "JOIN products p ON oi2.product_id = p.product_id " +
                     "WHERE oi1.product_id = ? " +
                     "  AND oi2.product_id <> ? " +
                     "  AND p.is_active = 1 " +
                     "GROUP BY p.product_id " +
                     "ORDER BY frequency DESC " +
                     "LIMIT 8";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return products;
    }

    @Override
    public List<Product> getTrendingProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, " +
                     "  ( " +
                     "    COALESCE(orders_cnt.total_orders, 0) + " +
                     "    COALESCE(wishes.wish_count, 0) + " +
                     "    COALESCE(reviews.avg_rating, 0.0) + " +
                     "    COALESCE(reviews.rev_count, 0) " +
                     "  ) AS trending_score " +
                     "FROM products p " +
                     "LEFT JOIN ( " +
                     "  SELECT product_id, COUNT(DISTINCT order_id) AS total_orders " +
                     "  FROM order_items " +
                     "  GROUP BY product_id " +
                     ") orders_cnt ON p.product_id = orders_cnt.product_id " +
                     "LEFT JOIN ( " +
                     "  SELECT product_id, COUNT(*) AS wish_count " +
                     "  FROM ( " +
                     "    SELECT product_id FROM wishlist " +
                     "    UNION ALL " +
                     "    SELECT product_id FROM wishlist_items " +
                     "  ) combined_wishes " +
                     "  GROUP BY product_id " +
                     ") wishes ON p.product_id = wishes.product_id " +
                     "LEFT JOIN ( " +
                     "  SELECT product_id, AVG(rating) AS avg_rating, COUNT(*) AS rev_count " +
                     "  FROM product_reviews " +
                     "  WHERE is_active = 1 " +
                     "  GROUP BY product_id " +
                     ") reviews ON p.product_id = reviews.product_id " +
                     "WHERE p.is_active = 1 " +
                     "ORDER BY trending_score DESC " +
                     "LIMIT 8";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return products;
    }

    @Override
    public List<Product> getNewArrivals(int limit) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE is_active = 1 ORDER BY product_id DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return products;
    }

    /* =========================================
       ENTERPRISE INVENTORY & SIZE MANAGEMENT (PHASE 6.2)
     ========================================= */

    @Override
    public List<ProductSize> getProductSizes(int productId) {
        List<ProductSize> list = new ArrayList<>();
        String sql = "SELECT * FROM product_sizes WHERE product_id = ? ORDER BY size_label";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductSize size = new ProductSize();
                    size.setProductSizeId(rs.getInt("product_size_id"));
                    size.setProductId(rs.getInt("product_id"));
                    size.setSizeLabel(rs.getString("size_label"));
                    size.setStockQuantity(rs.getInt("stock_quantity"));
                    size.setSkuCode(rs.getString("sku_code"));
                    size.setAvailable(rs.getBoolean("is_available"));
                    size.setVersion(rs.getInt("version"));
                    list.add(size);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return list;
    }

    @Override
    public boolean updateProductSize(ProductSize size) {
        String sql = "UPDATE product_sizes SET stock_quantity = ?, sku_code = ?, is_available = ?, version = version + 1 WHERE product_size_id = ? AND version = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, size.getStockQuantity());
            ps.setString(2, size.getSkuCode());
            ps.setBoolean(3, size.isAvailable());
            ps.setInt(4, size.getProductSizeId());
            ps.setInt(5, size.getVersion());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean updateProductInventory(List<ProductSize> sizes) {
        if (sizes == null || sizes.isEmpty()) {
            return true;
        }
        String sql = "UPDATE product_sizes SET stock_quantity = ?, sku_code = ?, is_available = ?, version = version + 1 WHERE product_size_id = ? AND version = ?";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (ProductSize size : sizes) {
                    ps.setInt(1, size.getStockQuantity());
                    ps.setString(2, size.getSkuCode());
                    ps.setBoolean(3, size.isAvailable());
                    ps.setInt(4, size.getProductSizeId());
                    ps.setInt(5, size.getVersion());
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                for (int res : results) {
                    if (res == PreparedStatement.EXECUTE_FAILED || res == 0) {
                        con.rollback();
                        return false;
                    }
                }
                con.commit();
                return true;
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
            if (con != null) {
                try { con.rollback(); } catch (Exception ignored) {}
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {}
            }
        }
        return false;
    }

    @Override
    public boolean logInventoryChange(int productId, String sizeLabel, int oldQty, int newQty, String actionBy, String adjType, String remarks) {
        String sql = "INSERT INTO inventory_history (product_id, size_label, old_qty, new_qty, action_by, adjustment_type, remarks) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, sizeLabel);
            ps.setInt(3, oldQty);
            ps.setInt(4, newQty);
            ps.setString(5, actionBy);
            ps.setString(6, adjType);
            ps.setString(7, remarks);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public List<InventoryHistory> getInventoryHistory(int productId, int limit) {
        List<InventoryHistory> list = new ArrayList<>();
        String sql = "SELECT * FROM inventory_history WHERE product_id = ? ORDER BY created_at DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InventoryHistory h = new InventoryHistory();
                    h.setHistoryId(rs.getInt("history_id"));
                    h.setProductId(rs.getInt("product_id"));
                    h.setSizeLabel(rs.getString("size_label"));
                    h.setOldQty(rs.getInt("old_qty"));
                    h.setNewQty(rs.getInt("new_qty"));
                    h.setActionBy(rs.getString("action_by"));
                    h.setAdjustmentType(rs.getString("adjustment_type"));
                    h.setRemarks(rs.getString("remarks"));
                    h.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(h);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return list;
    }

    @Override
    public boolean isSkuExists(String sku, int excludeSizeId) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM product_sizes WHERE sku_code = ? AND product_size_id != ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sku.trim());
            ps.setInt(2, excludeSizeId);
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
    public boolean isSizeUsedInOrders(int productSizeId) {
        String sql = "SELECT COUNT(*) FROM order_items oi " +
                     "JOIN product_sizes ps ON oi.product_id = ps.product_id AND oi.size_label = ps.size_label " +
                     "WHERE ps.product_size_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productSizeId);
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
    public boolean initializeDefaultSizes(int productId, String productName, int categoryId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // 1. Check if sizes already exist for this product (Duplicate Protection)
            String checkSql = "SELECT COUNT(*) FROM product_sizes WHERE product_id = ?";
            try (PreparedStatement psCheck = con.prepareStatement(checkSql)) {
                psCheck.setInt(1, productId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Inventory already exists for this product.");
                    }
                }
            }

            // 2. Generate and Insert Default Size Records
            String[] defaultSizes = getDefaultSizes(productName, categoryId);
            String insertSql = "INSERT INTO product_sizes (product_id, size_label, stock_quantity, sku_code, is_available) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                for (String sizeLabel : defaultSizes) {
                    psInsert.setInt(1, productId);
                    psInsert.setString(2, sizeLabel);
                    psInsert.setInt(3, 0); // Default stock = 0
                    psInsert.setString(4, "SKU-" + productId + "-" + sizeLabel.replaceAll("\\s+", "").toUpperCase());
                    psInsert.setBoolean(5, true); // available by default
                    psInsert.addBatch();
                }
                psInsert.executeBatch();
            }

            con.commit();

            // Log initialization to inventory history
            logInventoryChange(productId, "All", 0, 0, "System Initialization", "INITIAL_STOCK", "Initialized default sizes");
            return true;
        } catch (IllegalStateException e) {
            // Re-throw state checks to propagate back to controller
            throw e;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
            if (con != null) {
                try { con.rollback(); } catch (Exception ignored) {}
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {}
            }
        }
        return false;
    }

    private String[] getDefaultSizes(String name, int categoryId) {
        String nameLower = name != null ? name.toLowerCase() : "";
        if (nameLower.contains("sneakers") || nameLower.contains("shoes")) {
            return new String[]{"6", "7", "8", "9", "10", "11"};
        } else if (nameLower.contains("watch")) {
            return new String[]{"Free Size"};
        } else if (nameLower.contains("cap")) {
            return new String[]{"Free Size"};
        } else if (categoryId == 4) {
            return new String[]{"One Size"};
        } else if (categoryId == 2) {
            // Women Clothing
            return new String[]{"XS", "S", "M", "L", "XL"};
        } else {
            // Men or General Clothing
            return new String[]{"XS", "S", "M", "L", "XL", "XXL"};
        }
    }
}
