<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.Order" %>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>HiDrip - My Orders</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/orders.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>

<body>

<!-- NAVBAR -->
<jsp:include page="partials/navbar.jsp" />

<!-- ORDERS SECTION -->
<section class="orders-section">
    <div class="container">
        <h1 class="orders-title">My Orders</h1>

        <%
        List<Order> orders = (List<Order>) request.getAttribute("orders");
        if (orders == null || orders.isEmpty()) {
        %>
            <div class="empty-orders">
                <i class="fa-solid fa-box-open"></i>
                <h2>No Orders Yet</h2>
                <p>Start shopping and place your first order.</p>
                <a href="${pageContext.request.contextPath}/products" class="primary-btn">Shop Now</a>
            </div>
        <%
        } else {
        %>
            <div class="orders-container-new">
            <%
            for (Order order : orders) {
                String status = order.getOrderStatus();
                boolean canCancel =
                	    "PLACED".equalsIgnoreCase(status)
                	 || "PENDING".equalsIgnoreCase(status)
                	 || "CONFIRMED".equalsIgnoreCase(status)
                	 || "PROCESSING".equalsIgnoreCase(status);
                
                int totalItems = 0;
                if (order.getOrderItems() != null) {
                    for (com.hidrip.model.OrderItem item : order.getOrderItems()) {
                        totalItems += item.getQuantity();
                    }
                }
                
                // Status Badge config
                String statusClass = "";
                String statusIcon = "";
                String statusLabel = "";

                if ("PENDING".equalsIgnoreCase(status)) {
                    statusClass = "badge-pending";
                    statusIcon = "fa-solid fa-clock";
                    statusLabel = "Pending";
                } else if ("CONFIRMED".equalsIgnoreCase(status)) {
                    statusClass = "badge-confirmed";
                    statusIcon = "fa-solid fa-circle-check";
                    statusLabel = "Confirmed";
                } else if ("PACKED".equalsIgnoreCase(status)) {
                    statusClass = "badge-packed";
                    statusIcon = "fa-solid fa-box-archive";
                    statusLabel = "Packed";
                } else if ("SHIPPED".equalsIgnoreCase(status)) {
                    statusClass = "badge-shipped";
                    statusIcon = "fa-solid fa-truck-fast";
                    statusLabel = "Shipped";
                } else if ("OUT_FOR_DELIVERY".equalsIgnoreCase(status)) {
                    statusClass = "badge-out-delivery";
                    statusIcon = "fa-solid fa-truck-ramp-box";
                    statusLabel = "Out for Delivery";
                } else if ("DELIVERED".equalsIgnoreCase(status)) {
                    statusClass = "badge-delivered";
                    statusIcon = "fa-solid fa-circle-check";
                    statusLabel = "Delivered";
                } else if ("CANCELLED".equalsIgnoreCase(status)) {
                    statusClass = "badge-cancelled";
                    statusIcon = "fa-solid fa-circle-xmark";
                    statusLabel = "Cancelled";
                } else {
                    statusClass = "badge-default";
                    statusIcon = "fa-solid fa-box";
                    statusLabel = status;
                }
                
                // Progress Step index
         int activeStep = 1;

if ("PLACED".equalsIgnoreCase(status)
        || "PENDING".equalsIgnoreCase(status)) {

    activeStep = 1;

}
else if ("CONFIRMED".equalsIgnoreCase(status)
        || "PROCESSING".equalsIgnoreCase(status)) {

    activeStep = 2;

}
else if ("PACKED".equalsIgnoreCase(status)) {

    activeStep = 3;

}
else if ("SHIPPED".equalsIgnoreCase(status)) {

    activeStep = 4;

}
else if ("OUT_FOR_DELIVERY".equalsIgnoreCase(status) || "OUT FOR DELIVERY".equalsIgnoreCase(status)) {

    activeStep = 5;

}
else if ("DELIVERED".equalsIgnoreCase(status)) {

    activeStep = 6;

}

                boolean isCancelled = "CANCELLED".equalsIgnoreCase(status);
            %>
                <div class="order-card-new">
                    <!-- ORDER SUMMARY HEADER -->
                    <div class="order-header-new">
                        <div class="header-meta-grid">
                            <div class="meta-item">
                                <span class="meta-label">ORDER PLACED</span>
                                <span class="meta-val"><%= new java.text.SimpleDateFormat("dd MMM yyyy").format(order.getOrderDate()) %></span>
                            </div>
                            <div class="meta-item">
                                <span class="meta-label">TOTAL AMOUNT</span>
                                <span class="meta-val highlight">₹<%= (int)order.getTotalAmount() %></span>
                            </div>
                            <div class="meta-item">
                                <span class="meta-label">ITEMS</span>
                                <span class="meta-val"><%= totalItems %> <%= totalItems == 1 ? "Item" : "Items" %></span>
                            </div>
                            <div class="meta-item">
                                <span class="meta-label">PAYMENT METHOD</span>
                                <span class="meta-val"><%= order.getPaymentMethod() %></span>
                            </div>
                            <div class="meta-item order-id-item">
                                <span class="meta-label">ORDER ID</span>
                                <span class="meta-val">#<%= order.getOrderId() %></span>
                            </div>
                        </div>
                        <div class="header-status-badge">
                            <span class="status-badge-pill <%= statusClass %>">
                                <i class="<%= statusIcon %>"></i> <%= statusLabel %>
                            </span>
                        </div>
                    </div>

                    <!-- ORDER ITEMS LIST -->
                    <div class="order-items-list-new">
                        <%
                        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                            for (com.hidrip.model.OrderItem item : order.getOrderItems()) {
                                com.hidrip.model.Product p = item.getProduct();
                        %>
                                <div class="order-item-new">
                                    <img src="${pageContext.request.contextPath}/<%= com.hidrip.util.XSSUtils.escapeHtml(p.getImageUrl()) %>" alt="<%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName() != null ? p.getProductName() : "Product") %>" class="order-item-img-new">
                                    <div class="order-item-info-new">
                                        <span class="order-item-brand-new"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getBrand()) %></span>
                                        <h4 class="order-item-title-new"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName() != null ? p.getProductName() : "Product #" + p.getProductId()) %></h4>
                                        <div class="order-item-qty-price-new">
                                            <span class="qty-label">Qty: <%= item.getQuantity() %></span>
                                            <span class="price-val">₹<%= (int)item.getUnitPrice() %></span>
                                        </div>
                                    </div>
                                    
                                    <% if ("DELIVERED".equalsIgnoreCase(status)) { %>
                                        <div class="order-item-action-new">
                                            <a href="${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>#reviews" class="btn-review-write-new">
                                                <i class="fa-solid fa-star"></i> Write Review
                                            </a>
                                        </div>
                                    <% } %>
                                </div>
                        <%
                            }
                        } else {
                        %>
                            <p class="no-items-text">No products found in this order.</p>
                        <% } %>
                    </div>

                    <!-- PAYMENT SUMMARY -->
                    <div class="payment-summary-box" style="margin: 20px; padding: 20px; background: #fafafa; border-radius: 16px; border: 1px solid #f1f5f9;">
                        <h4 style="font-size: 15px; font-weight: 600; color: #1e293b; margin-bottom: 12px;">Payment Summary</h4>
                        <div style="display: flex; flex-direction: column; gap: 8px; font-size: 14px; color: #475569;">
                            <div style="display: flex; justify-content: space-between;">
                                <span>Subtotal</span>
                                <span>₹<%= (int)order.getSubtotal() %></span>
                            </div>
                            <% if (order.getCouponDiscount() > 0) { %>
                                <div style="display: flex; justify-content: space-between; color: #16a34a; font-weight: 500;">
                                    <span>Coupon (<%= order.getCouponCode() != null ? order.getCouponCode() : "Promotion Applied" %>)</span>
                                    <span>-₹<%= (int)order.getCouponDiscount() %></span>
                                </div>
                            <% } %>
                            <div style="display: flex; justify-content: space-between;">
                                <span>Delivery</span>
                                <span><%= order.getDeliveryFee() > 0 ? "₹" + (int)order.getDeliveryFee() : "FREE" %></span>
                            </div>
                            <hr style="border: 0; border-top: 1px dashed #cbd5e1; margin: 4px 0;">
                            <div style="display: flex; justify-content: space-between; font-weight: 600; color: #1e293b; font-size: 15px;">
                                <span>Amount Paid</span>
                                <span>₹<%= (int)order.getFinalAmount() %></span>
                            </div>
                        </div>
                    </div>

                    <!-- ORDER TIMELINE TRACKER -->
                    <div class="timeline-container-new <%= isCancelled ? "cancelled-timeline" : "" %>">
                        <% if (isCancelled) { %>
                            <div class="cancelled-track-message">
                                <i class="fa-solid fa-circle-xmark"></i> This order was cancelled.
                            </div>
                        <% } else { %>
                            <div class="timeline-track">
                                <div class="timeline-progress-bar" style="width: <%= ((activeStep - 1) * 20) %>%;"></div>
                            </div>
                            <div class="timeline-steps">
                                <div class="timeline-step <%= activeStep >= 1 ? "completed" : "" %>">
                                    <div class="step-dot"><i class="fa-solid fa-check"></i></div>
                                    <span class="step-label">Ordered</span>
                                </div>
                                <div class="timeline-step <%= activeStep >= 2 ? "completed" : "" %>">
                                    <div class="step-dot"><i class="fa-solid fa-check"></i></div>
                                    <span class="step-label">Confirmed</span>
                                </div>
                                <div class="timeline-step <%= activeStep >= 3 ? "completed" : "" %>">
                                    <div class="step-dot"><i class="fa-solid fa-check"></i></div>
                                    <span class="step-label">Packed</span>
                                </div>
                                <div class="timeline-step <%= activeStep >= 4 ? "completed" : "" %>">
                                    <div class="step-dot"><i class="fa-solid fa-check"></i></div>
                                    <span class="step-label">Shipped</span>
                                </div>
                                <div class="timeline-step <%= activeStep >= 5 ? "completed" : "" %>">
                                    <div class="step-dot"><i class="fa-solid fa-check"></i></div>
                                    <span class="step-label">Out for Delivery</span>
                                </div>
                                <div class="timeline-step <%= activeStep >= 6 ? "completed" : "" %>">
                                    <div class="step-dot"><i class="fa-solid fa-check"></i></div>
                                    <span class="step-label">Delivered</span>
                                </div>
                            </div>
                        <% } %>
                    </div>

                    <!-- SHIPPING ADDRESS -->
                    <div class="order-address-new">
                        <span class="address-label"><i class="fa-solid fa-location-dot"></i> Delivery Address</span>
                        <p class="address-text"><%= order.getDeliveryAddress() %></p>
                    </div>

                    <!-- BOTTOM ACTION DECKS -->
                    <div class="order-actions-bar-new">
                        <div class="actions-left" style="display: flex; gap: 10px; align-items: center;">
                            <a href="${pageContext.request.contextPath}/order-details?id=<%= order.getOrderId() %>" class="btn-order-action-new btn-view-details-new">
                                <i class="fa-solid fa-info-circle"></i> View Details
                            </a>
                            
                            <% if (!"CANCELLED".equalsIgnoreCase(status)) { %>
                                <a href="${pageContext.request.contextPath}/track-order?id=<%= order.getOrderId() %>" class="btn-order-action-new btn-track-new" style="background: #111; color: #fff; border-color: #111; display: inline-flex; align-items: center; gap: 5px;">
                                    <i class="fa-solid fa-truck-fast"></i> Track Package
                                </a>
                            <% } %>

                            <% if (!"CANCELLED".equalsIgnoreCase(status)) { %>
                                <a href="${pageContext.request.contextPath}/download-invoice?id=<%= order.getOrderId() %>" class="btn-order-action-new btn-invoice-new" style="background: #fff; color: #111; border: 1px solid #e2e8f0; display: inline-flex; align-items: center; gap: 5px;">
                                    <i class="fa-solid fa-file-arrow-down"></i> Download Invoice
                                </a>
                            <% } else { %>
                                <button type="button" class="btn-order-action-new btn-invoice-disabled-new" disabled title="Invoice not available for cancelled orders">
                                    <i class="fa-solid fa-file-arrow-down"></i> Download Invoice
                                </button>
                            <% } %>
                        </div>
                        
                        <div class="actions-right" style="display: flex; gap: 10px; align-items: center;">
                            <% if ("DELIVERED".equalsIgnoreCase(status)) { %>
                                <a href="${pageContext.request.contextPath}/order-details?id=<%= order.getOrderId() %>" class="btn-order-action-new btn-review-new" style="background: #fff; color: #111; border: 1px solid #e2e8f0; display: inline-flex; align-items: center; gap: 5px;">
                                    <i class="fa-solid fa-star"></i> Write Review
                                </a>
                                <a href="${pageContext.request.contextPath}/" class="btn-order-action-new btn-buy-again-new" style="background: #111; color: #fff; border-color: #111; display: inline-flex; align-items: center; gap: 5px;">
                                    <i class="fa-solid fa-rotate-right"></i> Buy Again
                                </a>
                            <% } %>

                            <% if (canCancel) { %>
                                <form action="${pageContext.request.contextPath}/cancel-order" method="post" style="display:inline;" onsubmit="return confirm('Are you sure you want to cancel this order?');">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="<%= order.getOrderId() %>">
                                    <button type="submit" class="btn-order-action-new btn-cancel-new">
                                        <i class="fa-solid fa-ban"></i> Cancel Order
                                    </button>
                                </form>
                            <% } %>
                        </div>
                    </div>
                </div>
            <%
            }
            %>
            </div>
        <%
        }
        %>
    </div>
</section>

<!-- FOOTER -->
<jsp:include page="partials/footer.jsp" />

</body>
</html>
