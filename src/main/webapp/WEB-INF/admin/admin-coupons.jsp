<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.Coupon" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin - Manage Coupons</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-products.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-actions.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/coupon.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body>
<div class="admin-layout">
    <jsp:include page="partials/navbar.jsp" />
    
    <main class="admin-main">
        <div class="topbar">
            <h1>Manage Coupons</h1>
            <button type="button" class="add-btn" onclick="openAddModal()">+ Add Coupon</button>
        </div>

        <table class="products-table">
            <thead>
                <tr>
                    <th>Code</th>
                    <th>Name</th>
                    <th>Discount</th>
                    <th>Min Order</th>
                    <th>Usage</th>
                    <th>Start Date</th>
                    <th>Expiry Date</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
            <%
            List<Coupon> coupons = (List<Coupon>) request.getAttribute("coupons");
            if (coupons != null && !coupons.isEmpty()) {
                for (Coupon c : coupons) {
            %>
                <tr>
                    <td><strong><%= c.getCouponCode() %></strong></td>
                    <td><%= com.hidrip.util.XSSUtils.escapeHtml(c.getCouponName()) %></td>
                    <td>
                        <%= c.getDiscountType().equals("PERCENTAGE") ? (int)c.getDiscountValue() + "%" : "₹" + (int)c.getDiscountValue() %>
                        <% if (c.getMaximumDiscount() != null) { %>
                            <br><small style="color: #6b7280;">Max: ₹<%= c.getMaximumDiscount().intValue() %></small>
                        <% } %>
                    </td>
                    <td>₹<%= (int)c.getMinimumOrderAmount() %></td>
                    <td>
                        <%= c.getUsedCount() %> / <%= c.getUsageLimit() != null ? c.getUsageLimit() : "∞" %>
                    </td>
                    <td><%= c.getStartDate() != null ? c.getStartDate().toString() : "N/A" %></td>
                    <td><%= c.getExpiryDate() != null ? c.getExpiryDate().toString() : "N/A" %></td>
                    <td>
                        <span class="status-badge <%= c.getIsActive() == 1 ? "status-active" : "status-inactive" %>">
                            <%= c.getIsActive() == 1 ? "Active" : "Inactive" %>
                        </span>
                    </td>
                    <td>
                        <div style="display: flex; gap: 8px;">
                            <form action="${pageContext.request.contextPath}/admin/coupons" method="post" style="margin: 0;">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="couponId" value="<%= c.getCouponId() %>">
                                <input type="hidden" name="action" value="toggle">
                                <input type="hidden" name="isActive" value="<%= c.getIsActive() == 1 ? 0 : 1 %>">
                                <button type="submit" class="btn-edit-toggle" style="background: #f3f4f6; color: #374151; padding: 6px 12px; border-radius: 4px; border: 1px solid #d1d5db; font-size: 11px; cursor: pointer;">
                                    <%= c.getIsActive() == 1 ? "Deactivate" : "Activate" %>
                                </button>
                            </form>

                            <button type="button" class="btn-edit-toggle" style="background: #e0e7ff; color: #4338ca; padding: 6px 12px; border-radius: 4px; border: 1px solid #c7d2fe; font-size: 11px; cursor: pointer;"
                                onclick="openEditModal({
                                    id: '<%= c.getCouponId() %>',
                                    code: '<%= c.getCouponCode() %>',
                                    name: '<%= com.hidrip.util.XSSUtils.escapeHtml(c.getCouponName()) %>',
                                    desc: '<%= c.getDescription() != null ? com.hidrip.util.XSSUtils.escapeHtml(c.getDescription()) : "" %>',
                                    type: '<%= c.getDiscountType() %>',
                                    val: '<%= c.getDiscountValue() %>',
                                    minOrder: '<%= c.getMinimumOrderAmount() %>',
                                    maxDisc: '<%= c.getMaximumDiscount() != null ? c.getMaximumDiscount() : "" %>',
                                    start: '<%= c.getStartDate() != null ? c.getStartDate() : "" %>',
                                    expiry: '<%= c.getExpiryDate() != null ? c.getExpiryDate() : "" %>',
                                    limit: '<%= c.getUsageLimit() != null ? c.getUsageLimit() : "" %>',
                                    active: '<%= c.getIsActive() %>'
                                })">
                                Edit
                            </button>

                            <form action="${pageContext.request.contextPath}/admin/coupons" method="post" style="margin: 0;" onsubmit="return confirm('Delete this coupon code permanently?');">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="couponId" value="<%= c.getCouponId() %>">
                                <input type="hidden" name="action" value="delete">
                                <button type="submit" style="background: #fee2e2; color: #b91c1c; padding: 6px 12px; border-radius: 4px; border: 1px solid #fca5a5; font-size: 11px; cursor: pointer;">
                                    Delete
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            <%
                }
            } else {
            %>
                <tr>
                    <td colspan="9" style="text-align: center; color: #9ca3af; padding: 30px;">No coupon codes configured yet.</td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </main>
</div>

<!-- ========================================= -->
<!-- ADD COUPON MODAL -->
<!-- ========================================= -->
<div id="addModal" class="admin-coupon-modal">
    <div class="modal-content">
        <button class="modal-close" onclick="closeAddModal()">&times;</button>
        <h2>Add New Coupon</h2>
        <form action="${pageContext.request.contextPath}/admin/coupons" method="post" style="margin-top: 15px;">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="add">

            <div class="form-group" style="margin-bottom: 12px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Coupon Code *</label>
                <input type="text" name="couponCode" required placeholder="e.g. SUMMER50" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px; text-transform:uppercase;">
            </div>

            <div class="form-group" style="margin-bottom: 12px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Coupon Name *</label>
                <input type="text" name="couponName" required placeholder="e.g. Summer Sale 50%" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
            </div>

            <div class="form-group" style="margin-bottom: 12px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Description</label>
                <textarea name="description" placeholder="Short description of this promo code" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px; font-family:inherit;"></textarea>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 12px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Discount Type *</label>
                    <select name="discountType" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                        <option value="PERCENTAGE">PERCENTAGE</option>
                        <option value="FLAT">FLAT</option>
                    </select>
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Discount Value *</label>
                    <input type="number" name="discountValue" step="0.01" min="0" required placeholder="e.g. 10 or 250" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 12px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Min Order Amount *</label>
                    <input type="number" name="minimumOrderAmount" step="0.01" min="0" required placeholder="e.g. 999" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Max Discount</label>
                    <input type="number" name="maximumDiscount" step="0.01" min="0" placeholder="For percentage coupons" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 12px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Start Date</label>
                    <input type="date" name="startDate" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Expiry Date</label>
                    <input type="date" name="expiryDate" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
            </div>

            <div class="form-group" style="margin-bottom: 20px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Usage Limit (Total)</label>
                <input type="number" name="usageLimit" min="1" placeholder="Empty for infinite" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
            </div>

            <button type="submit" class="place-order-btn" style="background:#6C4DF6; width:100%; color:white; font-weight:700; padding:12px; border:none; border-radius:6px; cursor:pointer;">
                Create Coupon
            </button>
        </form>
    </div>
</div>

<!-- ========================================= -->
<!-- EDIT COUPON MODAL -->
<!-- ========================================= -->
<div id="editModal" class="admin-coupon-modal">
    <div class="modal-content">
        <button class="modal-close" onclick="closeEditModal()">&times;</button>
        <h2>Edit Coupon</h2>
        <form action="${pageContext.request.contextPath}/admin/coupons" method="post" style="margin-top: 15px;">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="couponId" id="edit-couponId">

            <div class="form-group" style="margin-bottom: 12px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Coupon Code *</label>
                <input type="text" name="couponCode" id="edit-couponCode" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px; text-transform:uppercase;">
            </div>

            <div class="form-group" style="margin-bottom: 12px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Coupon Name *</label>
                <input type="text" name="couponName" id="edit-couponName" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
            </div>

            <div class="form-group" style="margin-bottom: 12px;">
                <label style="font-weight: 700; font-size: 13px; color: #374151;">Description</label>
                <textarea name="description" id="edit-description" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px; font-family:inherit;"></textarea>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 12px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Discount Type *</label>
                    <select name="discountType" id="edit-discountType" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                        <option value="PERCENTAGE">PERCENTAGE</option>
                        <option value="FLAT">FLAT</option>
                    </select>
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Discount Value *</label>
                    <input type="number" name="discountValue" id="edit-discountValue" step="0.01" min="0" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 12px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Min Order Amount *</label>
                    <input type="number" name="minimumOrderAmount" id="edit-minimumOrderAmount" step="0.01" min="0" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Max Discount</label>
                    <input type="number" name="maximumDiscount" id="edit-maximumDiscount" step="0.01" min="0" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 12px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Start Date</label>
                    <input type="date" name="startDate" id="edit-startDate" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Expiry Date</label>
                    <input type="date" name="expiryDate" id="edit-expiryDate" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
            </div>

            <div style="display:flex; gap:12px; margin-bottom: 20px;">
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Usage Limit (Total)</label>
                    <input type="number" name="usageLimit" id="edit-usageLimit" min="1" style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                </div>
                <div style="flex:1;">
                    <label style="font-weight: 700; font-size: 13px; color: #374151;">Status *</label>
                    <select name="isActive" id="edit-isActive" required style="width:100%; padding:8px 12px; border:1px solid #d1d5db; border-radius:6px;">
                        <option value="1">Active</option>
                        <option value="0">Inactive</option>
                    </select>
                </div>
            </div>

            <button type="submit" class="place-order-btn" style="background:#6C4DF6; width:100%; color:white; font-weight:700; padding:12px; border:none; border-radius:6px; cursor:pointer;">
                Update Coupon
            </button>
        </form>
    </div>
</div>

<script>
    function openAddModal() {
        document.getElementById("addModal").classList.add("show");
    }
    function closeAddModal() {
        document.getElementById("addModal").classList.remove("show");
    }
    function openEditModal(c) {
        document.getElementById("edit-couponId").value = c.id;
        document.getElementById("edit-couponCode").value = c.code;
        document.getElementById("edit-couponName").value = c.name;
        document.getElementById("edit-description").value = c.desc;
        document.getElementById("edit-discountType").value = c.type;
        document.getElementById("edit-discountValue").value = c.val;
        document.getElementById("edit-minimumOrderAmount").value = c.minOrder;
        document.getElementById("edit-maximumDiscount").value = c.maxDisc;
        document.getElementById("edit-startDate").value = c.start;
        document.getElementById("edit-expiryDate").value = c.expiry;
        document.getElementById("edit-usageLimit").value = c.limit;
        document.getElementById("edit-isActive").value = c.active;
        document.getElementById("editModal").classList.add("show");
    }
    function closeEditModal() {
        document.getElementById("editModal").classList.remove("show");
    }
    
    // Close modal when clicking outside content
    window.onclick = function(event) {
        var addM = document.getElementById("addModal");
        var editM = document.getElementById("editModal");
        if (event.target == addM) {
            closeAddModal();
        }
        if (event.target == editM) {
            closeEditModal();
        }
    }
</script>
</body>
</html>
