import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.impl.ProductDAOImpl;
import com.hidrip.model.Product;
import com.hidrip.model.ProductSize;
import com.hidrip.util.DBConnection;

public class TestPhase71Integrity {
    public static void main(String[] args) {
        System.out.println("=== STARTING INTEGRITY AUDIT TEST ===");
        boolean passed = true;
        ProductDAO productDAO = new ProductDAOImpl();

        try {
            // 1. Check orphaned product 24 before initialization
            List<ProductSize> sizesBefore = productDAO.getProductSizes(24);
            System.out.println("Sizes before for Product 24: " + sizesBefore.size());

            // 2. Initialize default sizes for Product 24
            if (sizesBefore.isEmpty()) {
                System.out.println("Initializing default sizes for Product ID 24...");
                boolean successInit = productDAO.initializeDefaultSizes(24, "white Shirt", 1);
                if (successInit) {
                    System.out.println("[PASS] Default sizes initialized successfully.");
                } else {
                    System.out.println("[FAIL] Failed to initialize default sizes.");
                    passed = false;
                }
                
                List<ProductSize> sizesAfter = productDAO.getProductSizes(24);
                System.out.println("Sizes after for Product 24: " + sizesAfter.size());
                if (sizesAfter.size() != 6) {
                    System.out.println("[FAIL] Expected 6 sizes for clothing (XS, S, M, L, XL, XXL) but got " + sizesAfter.size());
                    passed = false;
                } else {
                    System.out.println("[PASS] 6 clothing size records verified.");
                }
            } else {
                System.out.println("Product 24 is already initialized (skipping init).");
            }

            // 3. Duplicate Protection Check
            System.out.println("Running Duplicate Protection validation...");
            try {
                productDAO.initializeDefaultSizes(24, "white Shirt", 1);
                System.out.println("[FAIL] Expected IllegalStateException when initializing already initialized product.");
                passed = false;
            } catch (IllegalStateException e) {
                System.out.println("[PASS] Got expected exception: " + e.getMessage());
            }

            // 4. Create new product and verify automatic sizes transactional setup
            System.out.println("Adding new product 'Integrity Leather Shoes' (Category: 1)...");
            Product p = new Product();
            p.setCategoryId(1);
            p.setProductName("Integrity Leather Shoes");
            p.setBrand("HiDrip");
            p.setDescription("Premium leather shoes");
            p.setPrice(4999.00);
            p.setDiscountPercent(10.0);
            p.setImageUrl("assets/images/shoes.jpg");
            p.setIsActive(1);

            boolean successAdd = productDAO.addProduct(p);
            if (successAdd && p.getProductId() > 0) {
                System.out.println("[PASS] Product created. Generated ID: " + p.getProductId());
                List<ProductSize> sizesNew = productDAO.getProductSizes(p.getProductId());
                System.out.println("Automatic sizes created count: " + sizesNew.size());
                
                // Expecting shoe sizes: 6, 7, 8, 9, 10, 11 -> 6 sizes
                if (sizesNew.size() == 6) {
                    System.out.println("[PASS] Category-based sizes (Shoes: 6-11) correctly initialized.");
                } else {
                    System.out.println("[FAIL] Expected 6 shoe sizes but got: " + sizesNew.size());
                    passed = false;
                }

                // Clean up new test product sizes and product
                try (Connection con = DBConnection.getConnection()) {
                    con.setAutoCommit(false);
                    try (PreparedStatement ps1 = con.prepareStatement("DELETE FROM product_sizes WHERE product_id = ?");
                         PreparedStatement ps2 = con.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
                        ps1.setInt(1, p.getProductId());
                        ps1.executeUpdate();
                        ps2.setInt(1, p.getProductId());
                        ps2.executeUpdate();
                        con.commit();
                        System.out.println("Cleaned up temporary test product and size configurations.");
                    } catch (Exception ex) {
                        con.rollback();
                        throw ex;
                    }
                }
            } else {
                System.out.println("[FAIL] Product creation failed.");
                passed = false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            passed = false;
        }

        System.out.println("==========================================");
        if (passed) {
            System.out.println("[SUCCESS] DATA INTEGRITY TEST PASSED!");
        } else {
            System.out.println("[FAILURE] DATA INTEGRITY TEST FAILED!");
        }
        System.out.println("==========================================");
    }
}
