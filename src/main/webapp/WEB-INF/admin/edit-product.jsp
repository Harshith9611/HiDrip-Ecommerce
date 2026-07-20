<%@ page language="java"
contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="com.hidrip.model.Product" %>
<%@ page import="com.hidrip.model.ProductSize" %>
<%@ page import="com.hidrip.model.InventoryHistory" %>
<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.util.InventoryConfig" %>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>

    Edit Product

</title>



<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/admin-add-product.css">



<link rel="stylesheet"
href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

</head>

<body>

<%
Product product =
(Product)
request.getAttribute(
        "product");
%>





<!-- ========================================= -->
<!-- ADMIN LAYOUT -->
<!-- ========================================= -->

<div class="admin-layout">





    <!-- ========================================= -->
    <!-- SIDEBAR -->
    <!-- ========================================= -->
    <jsp:include page="partials/navbar.jsp" />





    <!-- ========================================= -->
    <!-- MAIN -->
    <!-- ========================================= -->

    <main class="admin-main">



        <!-- TOPBAR -->

        <div class="topbar">

            <h1>

                Edit Product

            </h1>

        </div>





        <!-- FORM -->

        <div class="form-container">



            <form action="${pageContext.request.contextPath}/admin/edit-product"
                  method="post"
                  class="product-form">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">





                <!-- PRODUCT ID -->

                <input type="hidden"
                       name="productId"
                       value="<%= product.getProductId() %>">





                <!-- CATEGORY -->

                <div class="form-group">

                    <label>

                        Category

                    </label>



                    <select name="categoryId"
                            required>

                        <option value="1"
                        <%= product.getCategoryId() == 1 ? "selected" : "" %>>

                            Men

                        </option>



                        <option value="2"
                        <%= product.getCategoryId() == 2 ? "selected" : "" %>>

                            Women

                        </option>



                        <option value="3"
                        <%= product.getCategoryId() == 3 ? "selected" : "" %>>

                            Kids

                        </option>



                        <option value="4"
                        <%= product.getCategoryId() == 4 ? "selected" : "" %>>

                            Accessories

                        </option>

                    </select>

                </div>





                <!-- PRODUCT NAME -->

                <div class="form-group">

                    <label>

                        Product Name

                    </label>



                    <input type="text"
                           name="productName"
                           value="<%= product.getProductName() %>"
                           required>

                </div>





                <!-- BRAND -->

                <div class="form-group">

                    <label>

                        Brand

                    </label>



                    <input type="text"
                           name="brand"
                           value="<%= product.getBrand() %>"
                           required>

                </div>





                <!-- DESCRIPTION -->

                <div class="form-group">

                    <label>

                        Description

                    </label>



                    <textarea name="description"
                              rows="5"
                              required><%= product.getDescription() %></textarea>

                </div>





                <!-- PRICE -->

                <div class="form-group">

                    <label>

                        Price

                    </label>



                    <input type="number"
                           name="price"
                           step="0.01"
                           value="<%= product.getPrice() %>"
                           required>

                </div>





                <!-- DISCOUNT -->

                <div class="form-group">

                    <label>

                        Discount %

                    </label>



                    <input type="number"
                           name="discountPercent"
                           step="0.01"
                           value="<%= product.getDiscountPercent() %>"
                           required>

                </div>





                <!-- IMAGE URL -->

                <div class="form-group">

                    <label>

                        Image Path

                    </label>



                    <input type="text"
                           name="imageUrl"
                           value="<%= product.getImageUrl() %>"
                           required>

                </div>





                <!-- BUTTON -->

                <button type="submit"
                        class="submit-btn">

                    Update Product

                </button>

            </form>

        </div>

        <!-- COLLAPSIBLE INVENTORY SECTION (PHASE 6.2) -->
        <div class="collapsible-section" id="inventory-section">
            <div class="collapsible-header" onclick="toggleInventory()">
                <h2>
                    <i class="fa-solid fa-boxes-stacked"></i> Inventory & Sizes
                </h2>
                <i class="fa-solid fa-chevron-down toggle-icon" id="toggle-icon"></i>
            </div>
            
            <div class="collapsible-content" id="inventory-content" style="<%= (request.getParameter("success") != null || request.getParameter("error") != null) ? "display: block;" : "" %>">
                <div class="inventory-container">
                    
                    <!-- Alert Banners -->
                    <% if (request.getParameter("success") != null) { %>
                        <div class="alert-box success">
                        <i class="fa-solid fa-circle-check"></i> <%= com.hidrip.util.XSSUtils.escapeHtml(request.getParameter("success")) %>
                        </div>
                    <% } %>
                    <% if (request.getParameter("error") != null) { %>
                        <div class="alert-box error">
                        <i class="fa-solid fa-circle-exclamation"></i> <%= com.hidrip.util.XSSUtils.escapeHtml(request.getParameter("error")) %>
                        </div>
                    <% } %>

                    <%
                    List<ProductSize> productSizes = (List<ProductSize>) request.getAttribute("sizes");
                    List<InventoryHistory> inventoryHistory = (List<InventoryHistory>) request.getAttribute("inventoryHistory");

                    int availableSizes = 0;
                    int hiddenSizes = 0;
                    int totalInventory = 0;
                    int lowStockCount = 0;
                    int outOfStockCount = 0;

                    if (productSizes != null) {
                        for (ProductSize s : productSizes) {
                            if (s.isAvailable()) {
                                availableSizes++;
                                totalInventory += s.getStockQuantity();
                                if (s.getStockQuantity() == 0) {
                                    outOfStockCount++;
                                } else if (s.getStockQuantity() <= InventoryConfig.LOW_STOCK_THRESHOLD) {
                                    lowStockCount++;
                                }
                            } else {
                                hiddenSizes++;
                            }
                        }
                    }

                    // Find last updated details
                    String lastUpdatedText = "N/A";
                    if (inventoryHistory != null && !inventoryHistory.isEmpty()) {
                        for (InventoryHistory h : inventoryHistory) {
                            if (!"Customer Order".equals(h.getActionBy())) {
                                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a");
                                lastUpdatedText = sdf.format(h.getCreatedAt()) + " by " + h.getActionBy();
                                break;
                            }
                        }
                    }
                    %>

                    <!-- Last Updated Info -->
                    <div style="margin-bottom: 20px; font-size: 13.5px; color: #64748b; font-weight: 500;">
                        <i class="fa-regular fa-clock"></i> Last Updated: <span style="color: #1e293b; font-weight: 600;"><%= lastUpdatedText %></span>
                    </div>

                    <!-- Summary Grid -->
                    <div class="summary-grid">
                        <div class="summary-card">
                            <span class="label">Available Sizes</span>
                            <span class="value"><%= availableSizes %></span>
                        </div>
                        <div class="summary-card">
                            <span class="label">Hidden Sizes</span>
                            <span class="value"><%= hiddenSizes %></span>
                        </div>
                        <div class="summary-card">
                            <span class="label">Total Inventory</span>
                            <span class="value"><%= totalInventory %></span>
                        </div>
                        <div class="summary-card" style="border-color: #fed7aa; background: #fff7ed;">
                            <span class="label" style="color: #ea580c;">Low Stock</span>
                            <span class="value" style="color: #ea580c;"><%= lowStockCount %></span>
                        </div>
                        <div class="summary-card" style="border-color: #fca5a5; background: #fef2f2;">
                            <span class="label" style="color: #dc2626;">Out Of Stock</span>
                            <span class="value" style="color: #dc2626;"><%= outOfStockCount %></span>
                        </div>
                    </div>

                    <!-- Bulk Inventory Form -->
                    <form action="${pageContext.request.contextPath}/admin/product/inventory" method="post" id="inventory-form" onsubmit="return validateInventoryForm()">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="productId" value="<%= product.getProductId() %>">

                        <table class="inventory-table">
                            <thead>
                                <tr>
                                    <th>Size</th>
                                    <th>SKU Code</th>
                                    <th>Stock Qty</th>
                                    <th>Status</th>
                                    <th style="text-align: right;">Availability Toggle</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                if (productSizes != null && !productSizes.isEmpty()) {
                                    for (ProductSize s : productSizes) {
                                        String statusClass = "";
                                        String statusText = "";
                                        String stockStyle = "";

                                        // 1. Resolve stock level styling
                                        if (s.getStockQuantity() > 20) {
                                            stockStyle = "color: #10b981; font-weight: 700;";
                                        } else if (s.getStockQuantity() >= 6) {
                                            stockStyle = "color: #3b82f6; font-weight: 700;";
                                        } else if (s.getStockQuantity() >= 1) {
                                            stockStyle = "color: #f97316; font-weight: 700;";
                                        } else {
                                            stockStyle = "color: #ef4444; font-weight: 700;";
                                        }

                                        // 2. Resolve badge style and text
                                        if (!s.isAvailable()) {
                                            statusClass = "status-badge disabled-admin";
                                            statusText = "⚪ Hidden";
                                        } else if (s.getStockQuantity() == 0) {
                                            statusClass = "status-badge disabled-stock";
                                            statusText = "🔴 Out of Stock";
                                        } else if (s.getStockQuantity() <= InventoryConfig.LOW_STOCK_THRESHOLD) {
                                            statusClass = "status-badge";
                                            statusText = "🟠 Low Stock";
                                        } else if (s.getStockQuantity() <= 20) {
                                            statusText = "🔵 Available";
                                        } else {
                                            statusText = "🟢 In Stock";
                                        }
                                %>
                                    <tr>
                                        <td class="size-label-cell">
                                            <%= s.getSizeLabel() %>
                                            <input type="hidden" name="productSizeId" value="<%= s.getProductSizeId() %>">
                                        </td>
                                        <td>
                                            <input type="text" name="skuCode" value="<%= s.getSkuCode() != null ? s.getSkuCode() : "" %>" placeholder="e.g. SKU-<%= product.getProductId() %>-<%= s.getSizeLabel() %>" required class="input-sku">
                                        </td>
                                        <td>
                                            <input type="number" name="stockQuantity" value="<%= s.getStockQuantity() %>" min="0" required class="input-stock" style="<%= stockStyle %>">
                                        </td>
                                        <td>
                                            <% if (statusText.equals("🟠 Low Stock")) { %>
                                                <span class="status-badge" style="background: #ffedd5; color: #c2410c;"><%= statusText %></span>
                                            <% } else if (statusText.equals("🔵 Available")) { %>
                                                <span class="status-badge" style="background: #dbeafe; color: #1d4ed8;"><%= statusText %></span>
                                            <% } else { %>
                                                <span class="<%= statusClass %>"><%= statusText %></span>
                                            <% } %>
                                        </td>
                                        <td style="text-align: right;">
                                            <label class="switch">
                                                <input type="checkbox" name="available" value="<%= s.getProductSizeId() %>" <%= s.isAvailable() ? "checked" : "" %>>
                                                <span class="slider"></span>
                                            </label>
                                        </td>
                                    </tr>
                                <%
                                    }
                                } else { %>
                                    <tr>
                                        <td colspan="5" style="text-align: center; padding: 40px 20px;">
                                            <div style="max-width: 450px; margin: 0 auto; display: flex; flex-direction: column; align-items: center; gap: 12px;">
                                                <div style="font-size: 16px; font-weight: 700; color: #dc2626; display: flex; align-items: center; gap: 8px;">
                                                    <i class="fa-solid fa-triangle-exclamation"></i> This product has no inventory records.
                                                </div>
                                                <p style="font-size: 13px; color: #64748b; margin: 0; line-height: 1.5; text-align: center;">
                                                    Every product must have at least one size record in the database before it can be sold. Click the button below to automatically initialize category-specific size slots.
                                                </p>
                                                <button type="button" onclick="initializeDefaultInventory()" class="submit-btn" style="width: auto; padding: 10px 24px; background: #6c4df6; margin-top: 10px; display: inline-flex; align-items: center; gap: 8px; border-radius: 8px;">
                                                    <i class="fa-solid fa-arrows-rotate"></i> Initialize Inventory
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>

                        <!-- Bulk Adjustments Reason & Remarks -->
                        <div style="background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 16px; padding: 20px; margin-bottom: 25px; display: flex; flex-direction: column; gap: 15px;">
                            <h3 style="font-size: 15px; font-weight: 700; color: #1e293b; margin: 0;"><i class="fa-solid fa-pen-to-square"></i> Inventory Adjustment Log Details</h3>
                            <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 20px;">
                                <div class="form-group" style="gap: 5px;">
                                    <label style="font-size: 13.5px; color: #475569;">Adjustment Type</label>
                                    <select name="adjustmentType" style="padding: 10px 14px; border-radius: 8px; border: 1px solid #cbd5e1; background: white; font-size: 13.5px;">
                                        <option value="RESTOCK">RESTOCK - Restock from Supplier</option>
                                        <option value="MANUAL_ADJUSTMENT" selected>MANUAL_ADJUSTMENT - Manual Stock Correction</option>
                                        <option value="DAMAGED">DAMAGED - Damaged Items</option>
                                        <option value="RETURN">RETURN - Returned Items</option>
                                        <option value="INITIAL_STOCK">INITIAL_STOCK - Initial Inventory Setup</option>
                                        <option value="OTHER">OTHER - Other (specify remarks)</option>
                                    </select>
                                </div>
                                <div class="form-group" style="gap: 5px;">
                                    <label style="font-size: 13.5px; color: #475569;">Adjustment Remarks</label>
                                    <input type="text" name="remarks" placeholder="e.g. Received Supplier Shipment #41, count matching invoice" style="padding: 10px 14px; border-radius: 8px; border: 1px solid #cbd5e1; background: white; font-size: 13.5px;">
                                </div>
                            </div>
                        </div>

                        <!-- Form Actions -->
                        <div style="display: flex; gap: 15px; justify-content: flex-end;">
                            <button type="reset" class="submit-btn" style="background: #94a3b8; padding: 14px 28px; font-size: 14.5px;">
                                Reset Changes
                            </button>
                            <button type="submit" class="submit-btn" style="padding: 14px 28px; font-size: 14.5px;">
                                Save Inventory
                            </button>
                        </div>
                    </form>

                    <!-- Inventory Audit Log History -->
                    <div class="history-section">
                        <h3><i class="fa-solid fa-clock-rotate-left"></i> Recent Inventory History (Latest 20 Records)</h3>
                        <div style="max-height: 350px; overflow-y: auto; border: 1px solid #e2e8f0; border-radius: 12px; background: white;">
                            <table class="history-table">
                                <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>Admin/User</th>
                                        <th>Size</th>
                                        <th style="text-align: right;">Old Qty</th>
                                        <th style="text-align: right;">New Qty</th>
                                        <th>Adj Type</th>
                                        <th>Remarks</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                    if (inventoryHistory != null && !inventoryHistory.isEmpty()) {
                                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a");
                                        for (InventoryHistory h : inventoryHistory) {
                                    %>
                                        <tr>
                                            <td style="white-space: nowrap;"><%= sdf.format(h.getCreatedAt()) %></td>
                                            <td><strong><%= h.getActionBy() %></strong></td>
                                            <td style="font-weight: 600;"><%= h.getSizeLabel() %></td>
                                            <td style="text-align: right;"><%= h.getOldQty() %></td>
                                            <td style="text-align: right; font-weight: 700; color: <%= h.getNewQty() > h.getOldQty() ? "#10b981" : "#ef4444" %>;"><%= h.getNewQty() %></td>
                                            <td>
                                                <span class="status-badge" style="font-size: 11px; padding: 3px 8px; font-weight: 600;
                                                    <%= h.getAdjustmentType().equals("ORDER_PLACEMENT") ? "background: #fee2e2; color: #991b1b;" :
                                                        h.getAdjustmentType().equals("RESTOCK") ? "background: #d1fae5; color: #065f46;" :
                                                        "background: #f1f5f9; color: #475569;" %>">
                                                    <%= h.getAdjustmentType() %>
                                                </span>
                                            </td>
                                            <td><%= h.getRemarks() != null ? h.getRemarks() : "" %></td>
                                        </tr>
                                    <%
                                        }
                                    } else {
                                    %>
                                        <tr>
                                            <td colspan="7" style="text-align: center; color: #94a3b8; padding: 20px;">No inventory logs found.</td>
                                        </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>

                </div>
            </div>
        </div>

        <script>
            function toggleInventory() {
                const content = document.getElementById("inventory-content");
                const icon = document.getElementById("toggle-icon");
                if (content.style.display === "block") {
                    content.style.display = "none";
                    icon.style.transform = "rotate(0deg)";
                } else {
                    content.style.display = "block";
                    icon.style.transform = "rotate(180deg)";
                }
            }

            function initializeDefaultInventory() {
                if (confirm("Are you sure you want to initialize default sizes for this product?")) {
                    var form = document.createElement("form");
                    form.method = "POST";
                    form.action = "${pageContext.request.contextPath}/admin/product/inventory";
                    
                    var csrfInput = document.createElement("input");
                    csrfInput.type = "hidden";
                    csrfInput.name = "csrfToken";
                    csrfInput.value = "${sessionScope.csrfToken}";
                    form.appendChild(csrfInput);
                    
                    var idInput = document.createElement("input");
                    idInput.type = "hidden";
                    idInput.name = "productId";
                    idInput.value = "<%= product.getProductId() %>";
                    form.appendChild(idInput);
                    
                    var actionInput = document.createElement("input");
                    actionInput.type = "hidden";
                    actionInput.name = "action";
                    actionInput.value = "initialize";
                    form.appendChild(actionInput);
                    
                    document.body.appendChild(form);
                    form.submit();
                }
            }

            function validateInventoryForm() {
                const stocks = document.querySelectorAll(".input-stock");
                const skus = document.querySelectorAll(".input-sku");
                
                // 1. Validate non-negative stock
                for (let input of stocks) {
                    const qty = parseInt(input.value, 10);
                    if (isNaN(qty) || qty < 0) {
                        alert("Stock quantity cannot be negative.");
                        input.focus();
                        return false;
                    }
                }

                // 2. Validate duplicate SKUs
                const skuSet = new Set();
                for (let input of skus) {
                    const val = input.value.trim().toLowerCase();
                    if (val !== "") {
                        if (skuSet.has(val)) {
                            alert("Duplicate SKU code detected in your inputs: " + input.value);
                            input.focus();
                            return false;
                        }
                        skuSet.add(val);
                    }
                }

                return true;
            }

            // Expand collapsible section if query param redirects back with success or error
            document.addEventListener("DOMContentLoaded", function() {
                const urlParams = new URLSearchParams(window.location.search);
                if (urlParams.has("success") || urlParams.has("error")) {
                    const content = document.getElementById("inventory-content");
                    const icon = document.getElementById("toggle-icon");
                    if (content) content.style.display = "block";
                    if (icon) icon.style.transform = "rotate(180deg)";
                }
            });
        </script>
    </main>

</div>

</body>
</html>