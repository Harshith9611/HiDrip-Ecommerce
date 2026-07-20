<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c"%>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin - Order Tracking #${order.orderId}</title>
    <!-- Outfit Font & FontAwesome -->
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <!-- Admin styles -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-orders.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tracking.css">

    <style>
        body {
            background-color: #f7f9fc;
            font-family: 'Outfit', sans-serif;
        }
        .admin-card {
            background: #fff;
            border-radius: 16px;
            padding: 30px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.05);
            margin-bottom: 30px;
        }
        .admin-form-group {
            margin-bottom: 20px;
        }
        .admin-form-group label {
            display: block;
            font-weight: 600;
            margin-bottom: 8px;
            color: #333;
        }
        .admin-form-control {
            width: 100%;
            padding: 12px 16px;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            font-family: 'Outfit', sans-serif;
            font-size: 14px;
            box-sizing: border-box;
        }
        .admin-form-control:focus {
            outline: none;
            border-color: #7c3aed;
        }
        .alert-success {
            background: #f0fdf4;
            border: 1px solid #dcfce7;
            color: #16a34a;
            border-radius: 8px;
            padding: 12px 16px;
            margin-bottom: 20px;
        }
        .alert-danger {
            background: #fef2f2;
            border: 1px solid #fee2e2;
            color: #ef4444;
            border-radius: 8px;
            padding: 12px 16px;
            margin-bottom: 20px;
        }
        .btn-action-group {
            display: flex;
            gap: 15px;
            margin-top: 20px;
            flex-wrap: wrap;
        }
        .btn-status-action {
            padding: 12px 30px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s;
            font-family: 'Outfit', sans-serif;
        }
        .btn-status-confirm {
            background: #22c55e;
            color: #fff;
        }
        .btn-status-confirm:hover {
            background: #16a34a;
        }
        .btn-status-cancel {
            background: #ef4444;
            color: #fff;
        }
        .btn-status-cancel:hover {
            background: #dc2626;
        }
        .btn-status-next {
            background: #7c3aed;
            color: #fff;
        }
        .btn-status-next:hover {
            background: #6d28d9;
        }
        .final-state-msg {
            background: #f1f5f9;
            border: 1px solid #e2e8f0;
            color: #475569;
            padding: 15px;
            border-radius: 8px;
            font-weight: 600;
            text-align: center;
        }
        .grid-inputs {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px;
        }
        @media(max-width: 768px) {
            .grid-inputs {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>
<div class="admin-layout">
    <!-- SIDEBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <main class="main-content" style="padding: 30px; width: 100%; box-sizing: border-box;">
        
        <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
            <a href="${pageContext.request.contextPath}/admin/orders" style="color: #7c3aed; text-decoration: none; font-weight: 600;">
                <i class="fa-solid fa-arrow-left"></i> Back to Orders
            </a>
            <h2>Admin - Update Tracking (Order #${order.orderId})</h2>
        </div>

        <!-- Success/Error Messages -->
        <c:if test="${not empty sessionScope.trackingSuccess}">
            <div class="alert-success">
                <i class="fa-solid fa-circle-check"></i> ${sessionScope.trackingSuccess}
            </div>
            <c:remove var="trackingSuccess" scope="session" />
        </c:if>
        <c:if test="${not empty sessionScope.trackingError}">
            <div class="alert-danger">
                <i class="fa-solid fa-triangle-exclamation"></i> ${sessionScope.trackingError}
            </div>
            <c:remove var="trackingError" scope="session" />
        </c:if>

        <div class="admin-card">
            <h3 style="margin-top: 0; border-bottom: 1px solid #f1f5f9; padding-bottom: 10px; color: #111;">
                Order Current Status: 
                <span style="color: #7c3aed; font-weight: 700;">${order.orderStatus}</span>
            </h3>

            <!-- Payment Details Block -->
            <div style="background-color: #f8fafc; border: 1px solid #e2e8f0; padding: 15px; border-radius: 8px; margin-bottom: 20px; font-size: 14px;">
                <div style="display: flex; gap: 40px; flex-wrap: wrap;">
                    <div>
                        <span style="color: #64748b; font-weight: 500;">Payment Method:</span>
                        <strong style="color: #334155;">${order.paymentMethod}</strong>
                    </div>
                    <div>
                        <span style="color: #64748b; font-weight: 500;">Payment Gateway:</span>
                        <strong style="color: #7c3aed;">${order.paymentGateway != null ? order.paymentGateway : "COD"}</strong>
                    </div>
                    <div>
                        <span style="color: #64748b; font-weight: 500;">Payment Status:</span>
                        <strong style="color: ${order.paymentStatus == 'SUCCESS' ? '#16a34a' : '#d97706'};">${order.paymentStatus != null ? order.paymentStatus : "PENDING"}</strong>
                    </div>
                    <c:if test="${not empty order.razorpayPaymentId}">
                        <div>
                            <span style="color: #64748b; font-weight: 500;">Razorpay Payment ID:</span>
                            <strong style="font-family: monospace; color: #334155;">${order.razorpayPaymentId}</strong>
                        </div>
                    </c:if>
                    <c:if test="${not empty order.transactionTime}">
                        <div>
                            <span style="color: #64748b; font-weight: 500;">Transaction Time:</span>
                            <strong style="color: #334155;">${order.transactionTime}</strong>
                        </div>
                    </c:if>
                </div>
            </div>

            <form action="${pageContext.request.contextPath}/admin/order-tracking" method="post">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                <input type="hidden" name="orderId" value="${order.orderId}"/>

                <div class="grid-inputs">
                    <!-- Courier Partner -->
                    <div class="admin-form-group">
                        <label for="courier">Courier Partner</label>
                        <input type="text" id="courier" name="courier" class="admin-form-control" 
                               value="${order.courierPartner}" placeholder="e.g. Delhivery, Blue Dart, DTDC" />
                    </div>

                    <!-- Warehouse Dispatch -->
                    <div class="admin-form-group">
                        <label for="warehouse">Warehouse Location</label>
                        <input type="text" id="warehouse" name="warehouse" class="admin-form-control" 
                               value="${order.warehouse}" placeholder="e.g. Bangalore Fulfillment Center" />
                    </div>
                </div>

                <div class="grid-inputs">
                    <!-- Current Location -->
                    <div class="admin-form-group">
                        <label for="location">Current Location (Optional)</label>
                        <input type="text" id="location" name="location" class="admin-form-control" 
                               placeholder="e.g. Hyderabad Hub (Leave blank for default status location)" />
                    </div>

                    <!-- Remarks -->
                    <div class="admin-form-group">
                        <label for="remarks">Remarks / Description (Optional)</label>
                        <input type="text" id="remarks" name="remarks" class="admin-form-control" 
                               placeholder="e.g. Sorting facility reached (Leave blank for default remarks)" />
                    </div>
                </div>

                <h4 style="margin-top: 25px; margin-bottom: 10px; color: #333;">Next-Step Actions</h4>
                <div class="btn-action-group">
                    <c:choose>
                        <c:when test="${order.orderStatus == 'PLACED'}">
                            <button type="submit" name="status" value="CONFIRMED" class="btn-status-action btn-status-confirm">
                                <i class="fa-solid fa-clipboard-check"></i> Confirm Order
                            </button>
                            <button type="submit" name="status" value="CANCELLED" class="btn-status-action btn-status-cancel" 
                                    onclick="return confirm('Are you sure you want to cancel this order?');">
                                <i class="fa-solid fa-ban"></i> Cancel Order
                            </button>
                        </c:when>

                        <c:when test="${order.orderStatus == 'CONFIRMED'}">
                            <button type="submit" name="status" value="PACKED" class="btn-status-action btn-status-next">
                                <i class="fa-solid fa-box"></i> Pack Order
                            </button>
                            <button type="submit" name="status" value="CANCELLED" class="btn-status-action btn-status-cancel" 
                                    onclick="return confirm('Are you sure you want to cancel this order?');">
                                <i class="fa-solid fa-ban"></i> Cancel Order
                            </button>
                        </c:when>

                        <c:when test="${order.orderStatus == 'PACKED'}">
                            <button type="submit" name="status" value="SHIPPED" class="btn-status-action btn-status-next">
                                <i class="fa-solid fa-truck"></i> Ship Order
                            </button>
                        </c:when>

                        <c:when test="${order.orderStatus == 'SHIPPED'}">
                            <button type="submit" name="status" value="OUT_FOR_DELIVERY" class="btn-status-action btn-status-next">
                                <i class="fa-solid fa-truck-fast"></i> Out for Delivery
                            </button>
                        </c:when>

                        <c:when test="${order.orderStatus == 'OUT_FOR_DELIVERY' || order.orderStatus == 'OUT FOR DELIVERY'}">
                            <button type="submit" name="status" value="DELIVERED" class="btn-status-action btn-status-confirm">
                                <i class="fa-solid fa-house-circle-check"></i> Mark Delivered
                            </button>
                        </c:when>

                        <c:otherwise>
                            <div class="final-state-msg">
                                <i class="fa-solid fa-circle-info"></i> Order is in a final state: 
                                <span style="text-decoration: underline;">${order.orderStatus}</span>. No further status changes are permitted.
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </form>
        </div>

        <div class="admin-card">
            <h3 style="margin-top: 0; color: #333; border-bottom: 1px solid #f1f5f9; padding-bottom: 10px;">Tracking Log History</h3>
            <div class="history-timeline">
                <c:forEach var="event" items="${trackingHistory}">
                    <div class="history-item completed">
                        <div class="history-meta">
                            <span class="history-status">${event.status}</span>
                            <span class="history-time">
                                <fmt:formatDate value="${event.updatedAt}" pattern="dd MMM yyyy, hh:mm a" />
                            </span>
                        </div>
                        <p class="history-desc">${event.description}</p>
                        <c:if test="${not empty event.location}">
                            <div class="history-loc"><i class="fa-solid fa-location-dot" style="color: #cbd5e1; margin-right: 4px;"></i> ${event.location}</div>
                        </c:if>
                    </div>
                </c:forEach>
                <c:if test="${empty trackingHistory}">
                    <p style="color: #94a3b8; font-style: italic;">No events logged for this order yet.</p>
                </c:if>
            </div>
        </div>

    </main>
</div>

</body>
</html>
