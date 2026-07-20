package com.hidrip.controller;

import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

import com.hidrip.dao.ProductDAO;
import com.hidrip.dao.impl.ProductDAOImpl;
import com.hidrip.model.ProductSize;
import com.hidrip.model.User;
import com.hidrip.util.LoggerUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/product/inventory")
public class AdminInventoryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(AdminInventoryServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
            return;
        }

        String productIdStr = request.getParameter("productId");
        if (productIdStr == null || productIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        int productId = Integer.parseInt(productIdStr);
        ProductDAO productDAO = new ProductDAOImpl();

        String action = request.getParameter("action");
        if ("initialize".equalsIgnoreCase(action)) {
            try {
                com.hidrip.model.Product product = productDAO.getProductById(productId);
                if (product == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/products");
                    return;
                }
                boolean success = productDAO.initializeDefaultSizes(productId, product.getProductName(), product.getCategoryId());
                if (success) {
                    response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&success=Inventory+initialized+with+default+sizes.");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=Failed+to+initialize+inventory.");
                }
            } catch (IllegalStateException e) {
                response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
            } catch (Exception e) {
                logger.log(java.util.logging.Level.SEVERE, "Failed to initialize default sizes", e);
                response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=Error+initializing+sizes.");
            }
            return;
        }

        // 1. Parse size inputs
        String[] sizeIdStrs = request.getParameterValues("productSizeId");
        String[] stockStrs = request.getParameterValues("stockQuantity");
        String[] skuCodes = request.getParameterValues("skuCode");
        String[] availableIds = request.getParameterValues("available");

        String adjustmentType = request.getParameter("adjustmentType");
        String remarks = request.getParameter("remarks");

        if (adjustmentType == null || adjustmentType.trim().isEmpty()) {
            adjustmentType = "MANUAL_ADJUSTMENT";
        }
        if (remarks == null) {
            remarks = "";
        }

        Set<Integer> availableIdSet = new HashSet<>();
        if (availableIds != null) {
            for (String aid : availableIds) {
                availableIdSet.add(Integer.parseInt(aid));
            }
        }

        // Fetch current sizes from database to validate and compare
        List<ProductSize> dbSizes = productDAO.getProductSizes(productId);
        Map<Integer, ProductSize> dbSizesMap = new HashMap<>();
        for (ProductSize s : dbSizes) {
            dbSizesMap.put(s.getProductSizeId(), s);
        }

        List<ProductSize> updatedSizes = new ArrayList<>();
        Map<Integer, Integer> oldStocks = new HashMap<>();

        Set<String> inputSkus = new HashSet<>();

        if (sizeIdStrs != null) {
            for (int i = 0; i < sizeIdStrs.length; i++) {
                int sizeId = Integer.parseInt(sizeIdStrs[i]);
                int stock = Integer.parseInt(stockStrs[i]);
                String sku = skuCodes[i] != null ? skuCodes[i].trim() : "";

                // 2. Validate non-negative stock
                if (stock < 0) {
                    response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=Stock+quantity+cannot+be+negative.");
                    return;
                }

                // 3. Validate duplicate SKUs
                if (!sku.isEmpty()) {
                    if (inputSkus.contains(sku.toLowerCase())) {
                        response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=Duplicate+SKU+detected+in+your+inputs:+" + sku);
                        return;
                    }
                    inputSkus.add(sku.toLowerCase());

                    if (productDAO.isSkuExists(sku, sizeId)) {
                        response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=SKU+already+exists+globally:+" + sku);
                        return;
                    }
                }

                ProductSize dbSize = dbSizesMap.get(sizeId);
                if (dbSize == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=Invalid+size+record.");
                    return;
                }

                oldStocks.put(sizeId, dbSize.getStockQuantity());

                ProductSize updatedSize = new ProductSize();
                updatedSize.setProductSizeId(sizeId);
                updatedSize.setProductId(productId);
                updatedSize.setSizeLabel(dbSize.getSizeLabel());
                updatedSize.setStockQuantity(stock);
                updatedSize.setSkuCode(sku);
                updatedSize.setAvailable(availableIdSet.contains(sizeId));
                updatedSize.setVersion(dbSize.getVersion());

                updatedSizes.add(updatedSize);
            }
        }

        // 4. Perform Transaction-Safe Bulk Update (Optimistic Locking)
        boolean success = productDAO.updateProductInventory(updatedSizes);
        if (!success) {
            response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&error=Concurrency+conflict:+Inventory+was+modified+by+another+administrator.+Please+refresh+and+try+again.");
            return;
        }

        // 5. Log Inventory History for modified stock values
        String adminName = user.getFullName() + " (" + user.getEmail() + ")";
        for (ProductSize updated : updatedSizes) {
            int oldStock = oldStocks.get(updated.getProductSizeId());
            if (oldStock != updated.getStockQuantity()) {
                productDAO.logInventoryChange(
                    productId,
                    updated.getSizeLabel(),
                    oldStock,
                    updated.getStockQuantity(),
                    adminName,
                    adjustmentType,
                    remarks.trim().isEmpty() ? "Manual stock update" : remarks.trim()
                );
            }
        }

        logger.info("[AdminInventoryServlet] Bulk inventory update succeeded for product ID: " + productId + " by admin: " + user.getEmail());
        response.sendRedirect(request.getContextPath() + "/admin/edit-product?id=" + productId + "&success=Inventory+updated+successfully.");
    }
}
