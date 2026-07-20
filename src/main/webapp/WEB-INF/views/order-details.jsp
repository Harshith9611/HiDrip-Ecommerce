<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.Order" %>
<%@ page import="com.hidrip.model.OrderItem" %>
<%@ page import="com.hidrip.model.TrackingEvent" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip - Order Details</title>
    <!-- GLOBAL CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <!-- PAGE CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/order-details.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <style>
        .details-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 30px;
            margin-bottom: 40px;
        }
        @media(max-width: 768px) {
            .details-grid {
                grid-template-columns: 1fr;
            }
        }
        .info-card {
            background: white;
            border-radius: 24px;
            padding: 30px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.05);
        }
        .info-card h2 {
            font-size: 20px;
            margin-bottom: 20px;
            color: #0f172a;
            display: flex;
            align-items: center;
            gap: 10px;
            border-bottom: 1px solid #f1f5f9;
            padding-bottom: 12px;
        }
        .info-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 0;
            border-bottom: 1px dashed #f1f5f9;
        }
        .info-row:last-child {
            border-bottom: none;
        }
        .info-row span {
            color: #64748b;
            font-size: 14px;
        }
        .info-row strong {
            color: #0f172a;
            font-size: 15px;
        }
        .btn-download-inv {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            width: 100%;
            padding: 14px;
            background: linear-gradient(135deg, #7c3aed, #4f46e5);
            color: white !important;
            text-decoration: none;
            border-radius: 12px;
            font-weight: 600;
            margin-top: 15px;
            box-shadow: 0 4px 6px -1px rgba(124, 58, 237, 0.2);
            transition: all 0.2s;
        }
        .btn-download-inv:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 15px -3px rgba(124, 58, 237, 0.3);
        }
    </style>
</head>
<body>

    <!-- NAVBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- ORDER DETAILS SECTION -->
    <section class="order-details-section">
        <div class="container">
            <%
                Order order = (Order) request.getAttribute("order");
                List<OrderItem> items = (List<OrderItem>) request.getAttribute("orderItems");
                List<TrackingEvent> trackingHistory = (List<TrackingEvent>) request.getAttribute("trackingHistory");
            %>

            <!-- TITLE -->
            <h1 class="page-title">Order Details</h1>

            <!-- GRID FOR SUMMARIES -->
            <div class="details-grid">
                <!-- Card 1: Order Summary -->
                <div class="info-card">
                    <h2><i class="fa-solid fa-receipt" style="color: #7c3aed;"></i> Order Summary</h2>
                    <div class="info-row">
                        <span>Order Number</span>
                        <strong>#<%= order.getOrderId() %></strong>
                    </div>
                    <div class="info-row">
                        <span>Order Date</span>
                        <strong><%= order.getOrderDate() %></strong>
                    </div>
                    <div class="info-row">
                        <span>Status</span>
                        <strong class="status" style="background: #f0fdf4; color: #15803d; border-radius: 20px; padding: 4px 12px;"><%= order.getOrderStatus() %></strong>
                    </div>
                    <div class="info-row">
                        <span>Payment Method</span>
                        <strong><%= order.getPaymentMethod() %></strong>
                    </div>
                    <div class="info-row">
                        <span>Payment Gateway</span>
                        <strong style="color:#7c3aed; font-weight:700;"><%= order.getPaymentGateway() != null ? order.getPaymentGateway() : "COD" %></strong>
                    </div>
                    <div class="info-row">
                        <span>Payment Status</span>
                        <strong style="color:<%= "SUCCESS".equalsIgnoreCase(order.getPaymentStatus()) ? "#16a34a" : "#d97706" %>; font-weight:700;"><%= order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING" %></strong>
                    </div>
                    <% if (order.getRazorpayPaymentId() != null && !order.getRazorpayPaymentId().isEmpty()) { %>
                        <div class="info-row">
                            <span>Razorpay Payment ID</span>
                            <strong style="font-family:monospace;"><%= order.getRazorpayPaymentId() %></strong>
                        </div>
                    <% } %>
                    <% if (order.getTransactionTime() != null) { %>
                        <div class="info-row">
                            <span>Transaction Time</span>
                            <strong><%= order.getTransactionTime() %></strong>
                        </div>
                    <% } %>
                    <% if (!"CANCELLED".equalsIgnoreCase(order.getOrderStatus())) { %>
                        <a href="${pageContext.request.contextPath}/download-invoice?id=<%= order.getOrderId() %>" class="btn-download-inv">
                            <i class="fa-solid fa-file-arrow-down"></i> Download Invoice PDF
                        </a>
                    <% } %>
                </div>

                <!-- Card 2: Delivery & Courier Information -->
                <div class="info-card">
                    <h2><i class="fa-solid fa-truck" style="color: #4f46e5;"></i> Delivery Details</h2>
                    <div class="info-row">
                        <span>Shipping Address</span>
                        <strong><%= order.getDeliveryAddress() %></strong>
                    </div>
                    <div class="info-row">
                        <span>Estimated Delivery</span>
                        <strong><%= order.getEstimatedDeliveryDate() != null ? order.getEstimatedDeliveryDate() : "Calculating..." %></strong>
                    </div>
                    <div class="info-row">
                        <span>Courier Partner</span>
                        <strong><%= order.getCourierPartner() != null ? order.getCourierPartner() : "Assigning..." %></strong>
                    </div>
                    <div class="info-row">
                        <span>Tracking Number</span>
                        <strong><%= order.getTrackingNumber() != null ? order.getTrackingNumber() : "Assigning..." %></strong>
                    </div>
                    <div class="info-row">
                        <span>Fulfillment Center</span>
                        <strong><%= order.getWarehouse() != null ? order.getWarehouse() : "Bengaluru WH" %></strong>
                    </div>
                </div>
            </div>

            <div class="details-grid" style="margin-bottom: 40px;">
                <!-- Card 3: Payment Summary -->
                <div class="info-card">
                    <h2><i class="fa-solid fa-wallet" style="color: #2563eb;"></i> Payment Summary</h2>
                    <div class="info-row">
                        <span>Subtotal</span>
                        <strong>₹<%= (int)order.getSubtotal() %></strong>
                    </div>
                    <% if (order.getCouponDiscount() > 0) { %>
                        <div class="info-row" style="color: #16a34a;">
                            <span>Coupon Applied (<%= order.getCouponCode() != null ? order.getCouponCode() : "Promotion" %>)</span>
                            <strong>-₹<%= (int)order.getCouponDiscount() %></strong>
                        </div>
                    <% } %>
                    <div class="info-row">
                        <span>Delivery Fee</span>
                        <strong><%= order.getDeliveryFee() > 0 ? "₹" + (int)order.getDeliveryFee() : "FREE" %></strong>
                    </div>
                    <div class="info-row" style="border-top: 1px dashed #cbd5e1; padding-top: 15px; margin-top: 10px;">
                        <span>Grand Total Paid</span>
                        <strong style="font-size: 18px; color: #7c3aed;">₹<%= (int)order.getFinalAmount() %></strong>
                    </div>
                </div>

                <!-- Card 4: Tracking Updates Timeline -->
                <div class="info-card">
                    <h2><i class="fa-solid fa-map-location-dot" style="color: #059669;"></i> Real-Time Shipment Updates</h2>
                    <div style="max-height: 200px; overflow-y: auto; padding-right: 5px;">
                        <% if (trackingHistory != null && !trackingHistory.isEmpty()) { %>
                            <% for (TrackingEvent event : trackingHistory) { %>
                                <div style="display: flex; gap: 15px; margin-bottom: 15px; position: relative;">
                                    <div style="display: flex; flex-direction: column; align-items: center;">
                                        <div style="width: 12px; height: 12px; border-radius: 50%; background: #059669;"></div>
                                        <div style="width: 2px; flex: 1; background: #e2e8f0; margin-top: 4px;"></div>
                                    </div>
                                    <div>
                                        <span style="font-size: 11px; color: #94a3b8; display: block;"><%= event.getUpdatedAt() %></span>
                                        <strong style="font-size: 13px; color: #0f172a; display: block;"><%= com.hidrip.util.XSSUtils.escapeHtml(event.getStatus()) %> - <%= com.hidrip.util.XSSUtils.escapeHtml(event.getLocation()) %></strong>
                                        <span style="font-size: 12px; color: #475569;"><%= com.hidrip.util.XSSUtils.escapeHtml(event.getDescription()) %></span>
                                    </div>
                                </div>
                            <% } %>
                        <% } else { %>
                            <p style="color: #64748b; font-size: 14px;">No shipping events registered yet.</p>
                        <% } %>
                    </div>
                </div>
            </div>

            <!-- ORDER ITEMS -->
            <h2 style="font-size: 22px; font-weight: 700; margin-bottom: 20px; color: #0f172a;">Ordered Items</h2>
            <div class="items-container">
                <% for (OrderItem item : items) { %>
                    <div class="item-card">
                        <!-- IMAGE -->
                        <div class="item-image">
                            <img src="${pageContext.request.contextPath}/<%= com.hidrip.util.XSSUtils.escapeHtml(item.getProduct().getImageUrl()) %>"
                                 alt="<%= com.hidrip.util.XSSUtils.escapeHtml(item.getProduct().getProductName()) %>">
                        </div>
                        <!-- INFO -->
                        <div class="item-info">
                            <p class="brand"><%= com.hidrip.util.XSSUtils.escapeHtml(item.getProduct().getBrand()) %></p>
                            <h2><%= com.hidrip.util.XSSUtils.escapeHtml(item.getProduct().getProductName()) %></h2>
                            <p>Size: <%= com.hidrip.util.XSSUtils.escapeHtml(item.getSizeLabel() != null ? item.getSizeLabel() : "M") %> | Quantity: <%= item.getQuantity() %> | Price: ₹<%= (int)item.getUnitPrice() %> each</p>
                        </div>
                        <!-- PRICE -->
                        <div class="item-price">
                            ₹<%= (int)item.getTotalPrice() %>
                        </div>
                    </div>
                <% } %>
            </div>
        </div>
    </section>

    <!-- FOOTER -->
    <jsp:include page="partials/footer.jsp" />

</body>
</html>
