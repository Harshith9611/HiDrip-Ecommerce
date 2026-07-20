package com.hidrip.dao;

import java.util.List;

import com.hidrip.model.Product;
import com.hidrip.model.ProductSize;
import com.hidrip.model.InventoryHistory;

public interface ProductDAO {

    /* =========================================
       ADD PRODUCT
    ========================================= */

    boolean addProduct(Product product);
       


    /* =========================================
       GET ALL PRODUCTS
    ========================================= */

    List<Product> getAllProducts();



    /* =========================================
       GET PRODUCT BY ID
    ========================================= */

    Product getProductById(int productId);



    /* =========================================
       GET PRODUCTS BY CATEGORY
    ========================================= */

    List<Product> getProductsByCategory(int categoryId);



    /* =========================================
       SEARCH PRODUCTS
    ========================================= */

    List<Product> searchProducts(String keyword);



    /* =========================================
       FILTER PRODUCTS
    ========================================= */

    List<Product> filterProducts(String category,
                                 String brand);



    /* =========================================
       UPDATE PRODUCT
    ========================================= */

    boolean updateProduct(Product product);



    /* =========================================
       DELETE PRODUCT
    ========================================= */

    boolean deleteProduct(int productId);



    /* =========================================
       GET PRODUCT SIZES
    ========================================= */

    List<ProductSize> getSizesByProductId(int productId);

    /* =========================================
       ENTERPRISE PRODUCT DISCOVERY & SEARCH
    ========================================= */

    List<Product> getDiscoveredProducts(String searchKeyword, Integer categoryId, String brand, String size, 
                                       Double minPrice, Double maxPrice, Double minDiscount, Double minRating, 
                                       Boolean inStockOnly, Boolean newArrivalsOnly, String sortBy, int limit, int offset);

    int getDiscoveredProductsCount(String searchKeyword, Integer categoryId, String brand, String size, 
                                  Double minPrice, Double maxPrice, Double minDiscount, Double minRating, 
                                  Boolean inStockOnly, Boolean newArrivalsOnly);

    List<String> getUniqueBrands();

    List<Product> getProductsByIds(List<Integer> ids);

    List<Product> getRelatedProducts(int productId, int categoryId, String brand);

    List<Product> getCustomersAlsoBought(int productId);

    List<Product> getTrendingProducts();

    List<Product> getNewArrivals(int limit);

    /* =========================================
       ENTERPRISE INVENTORY & SIZE MANAGEMENT (PHASE 6.2)
     ========================================= */

    List<ProductSize> getProductSizes(int productId);

    boolean updateProductSize(ProductSize size);

    boolean updateProductInventory(List<ProductSize> sizes);

    boolean logInventoryChange(int productId, String sizeLabel, int oldQty, int newQty, String actionBy, String adjType, String remarks);

    List<InventoryHistory> getInventoryHistory(int productId, int limit);

    boolean isSkuExists(String sku, int excludeSizeId);

    boolean isSizeUsedInOrders(int productSizeId);

    boolean initializeDefaultSizes(int productId, String productName, int categoryId);
}
