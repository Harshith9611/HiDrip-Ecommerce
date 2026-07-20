<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c"%>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Track Order #${order.orderId} - HiDrip Enterprise</title>
    <!-- Outfit Font & FontAwesome -->
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <!-- Existing Layout styles -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <!-- Tracking Specific Styles -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tracking.css">
    
    <style>
        body {
            background-color: #f7f9fc;
            font-family: 'Outfit', sans-serif;
        }
        .btn-action {
            background: #7c3aed;
            color: #fff;
            padding: 10px 24px;
            border-radius: 30px;
            text-decoration: none;
            font-weight: 600;
            font-size: 14px;
            transition: all 0.3s;
            display: inline-block;
            border: 1px solid #7c3aed;
        }
        .btn-action:hover {
            background: #fff;
            color: #7c3aed;
            box-shadow: 0 4px 12px rgba(124, 58, 237, 0.2);
        }
        .btn-secondary {
            background: #fff;
            color: #666;
            border: 1px solid #e2e8f0;
            padding: 10px 24px;
            border-radius: 30px;
            text-decoration: none;
            font-weight: 600;
            font-size: 14px;
            transition: all 0.3s;
            display: inline-block;
        }
        .btn-secondary:hover {
            background: #f8fafc;
            color: #111;
        }
        .status-banner {
            border-radius: 16px;
            padding: 20px;
            margin-bottom: 30px;
            display: flex;
            align-items: center;
            gap: 15px;
            font-weight: 600;
            font-size: 16px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
        }
        .status-banner.banner-cancelled {
            background: #fef2f2;
            border: 1px solid #fee2e2;
            color: #ef4444;
        }
        .status-banner.banner-active {
            background: #f5f3ff;
            border: 1px solid #ede9fe;
            color: #7c3aed;
        }
        .status-banner.banner-completed {
            background: #f0fdf4;
            border: 1px solid #dcfce7;
            color: #16a34a;
        }
        .status-msg {
            margin: 0;
            font-size: 16px;
            font-weight: 600;
        }
        .status-msg.text-red {
            color: #ef4444;
        }
    </style>
</head>
<body>

    <!-- Include Header Component -->
    <jsp:include page="partials/navbar.jsp" />

    <c:set var="statusIndex" value="0" />
    <c:if test="${currentStatus == 'CONFIRMED'}"><c:set var="statusIndex" value="1" /></c:if>
    <c:if test="${currentStatus == 'PACKED'}"><c:set var="statusIndex" value="2" /></c:if>
    <c:if test="${currentStatus == 'SHIPPED'}"><c:set var="statusIndex" value="3" /></c:if>
    <c:if test="${currentStatus == 'OUT_FOR_DELIVERY' || currentStatus == 'OUT FOR DELIVERY'}"><c:set var="statusIndex" value="4" /></c:if>
    <c:if test="${currentStatus == 'DELIVERED'}"><c:set var="statusIndex" value="5" /></c:if>
    <c:set var="isCancelled" value="${currentStatus == 'CANCELLED'}" />

    <div class="container" style="padding-top: 120px; padding-bottom: 60px;">
        <div class="tracking-container">
            
            <!-- Contextual Status Message Banner -->
            <c:choose>
                <c:when test="${currentStatus == 'CANCELLED'}">
                    <div class="status-banner banner-cancelled">
                        <i class="fa-solid fa-circle-xmark fa-lg"></i>
                        <p class="status-msg text-red">This order has been cancelled.</p>
                    </div>
                </c:when>
                <c:when test="${currentStatus == 'DELIVERED'}">
                    <div class="status-banner banner-completed">
                        <i class="fa-solid fa-circle-check fa-lg"></i>
                        <p class="status-msg">Package delivered successfully.</p>
                    </div>
                </c:when>
                <c:when test="${currentStatus == 'OUT_FOR_DELIVERY' || currentStatus == 'OUT FOR DELIVERY'}">
                    <div class="status-banner banner-active">
                        <i class="fa-solid fa-truck-ramp-box fa-lg"></i>
                        <p class="status-msg">Your package is out for delivery today.</p>
                    </div>
                </c:when>
                <c:when test="${currentStatus == 'SHIPPED'}">
                    <div class="status-banner banner-active">
                        <i class="fa-solid fa-truck-fast fa-lg"></i>
                        <p class="status-msg">Your package is on the way.</p>
                    </div>
                </c:when>
                <c:when test="${currentStatus == 'PACKED'}">
                    <div class="status-banner banner-active">
                        <i class="fa-solid fa-box-open fa-lg"></i>
                        <p class="status-msg">Your items have been packed and are ready for shipment.</p>
                    </div>
                </c:when>
                <c:when test="${currentStatus == 'CONFIRMED'}">
                    <div class="status-banner banner-active">
                        <i class="fa-solid fa-clipboard-check fa-lg"></i>
                        <p class="status-msg">Your order has been confirmed and is being processed.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="status-banner banner-active">
                        <i class="fa-solid fa-hourglass-start fa-lg"></i>
                        <p class="status-msg">Your order has been received and is awaiting confirmation.</p>
                    </div>
                </c:otherwise>
            </c:choose>

            <div class="tracking-header">
                <div>
                    <h2>Track Order #${order.orderId}</h2>
                    <p style="margin: 5px 0 0 0; color: #64748b;">Placed on: 
                        <fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy, hh:mm a" />
                    </p>
                </div>
                <div class="order-meta">
                    <p>Tracking Number</p>
                    <span class="tracking-number">${not empty trackingNumber ? trackingNumber : 'Pending'}</span>
                </div>
            </div>

            <!-- Progress Timeline Component -->
            <div class="tracking-progress-wrapper">
                <div class="tracking-progress-bar">
                    <div class="tracking-progress-fill"></div>
                </div>
                
                <div class="tracking-steps">
                    <!-- STEP 1: PLACED -->
                    <div class="tracking-step 
                        <c:choose>
                            <c:when test="${isCancelled && statusIndex == 0}">cancelled</c:when>
                            <c:when test="${statusIndex == 0 && !isCancelled}">active</c:when>
                            <c:when test="${statusIndex > 0}">completed</c:when>
                            <c:otherwise>upcoming</c:otherwise>
                        </c:choose>">
                        <div class="step-icon-circle">
                            <i class="fa-solid fa-file-invoice"></i>
                        </div>
                        <div class="step-label">Order Placed</div>
                    </div>

                    <!-- STEP 2: CONFIRMED -->
                    <div class="tracking-step 
                        <c:choose>
                            <c:when test="${isCancelled && statusIndex == 1}">cancelled</c:when>
                            <c:when test="${statusIndex == 1 && !isCancelled}">active</c:when>
                            <c:when test="${statusIndex > 1}">completed</c:when>
                            <c:otherwise>upcoming</c:otherwise>
                        </c:choose>">
                        <div class="step-icon-circle">
                            <i class="fa-solid fa-circle-check"></i>
                        </div>
                        <div class="step-label">Confirmed</div>
                    </div>

                    <!-- STEP 3: PACKED -->
                    <div class="tracking-step 
                        <c:choose>
                            <c:when test="${isCancelled && statusIndex == 2}">cancelled</c:when>
                            <c:when test="${statusIndex == 2 && !isCancelled}">active</c:when>
                            <c:when test="${statusIndex > 2}">completed</c:when>
                            <c:otherwise>upcoming</c:otherwise>
                        </c:choose>">
                        <div class="step-icon-circle">
                            <i class="fa-solid fa-box"></i>
                        </div>
                        <div class="step-label">Packed</div>
                    </div>

                    <!-- STEP 4: SHIPPED -->
                    <div class="tracking-step 
                        <c:choose>
                            <c:when test="${isCancelled && statusIndex == 3}">cancelled</c:when>
                            <c:when test="${statusIndex == 3 && !isCancelled}">active</c:when>
                            <c:when test="${statusIndex > 3}">completed</c:when>
                            <c:otherwise>upcoming</c:otherwise>
                        </c:choose>">
                        <div class="step-icon-circle">
                            <i class="fa-solid fa-truck"></i>
                        </div>
                        <div class="step-label">Shipped</div>
                    </div>

                    <!-- STEP 5: OUT FOR DELIVERY -->
                    <div class="tracking-step 
                        <c:choose>
                            <c:when test="${isCancelled && statusIndex == 4}">cancelled</c:when>
                            <c:when test="${statusIndex == 4 && !isCancelled}">active</c:when>
                            <c:when test="${statusIndex > 4}">completed</c:when>
                            <c:otherwise>upcoming</c:otherwise>
                        </c:choose>">
                        <div class="step-icon-circle">
                            <i class="fa-solid fa-truck-fast"></i>
                        </div>
                        <div class="step-label">Out For Delivery</div>
                    </div>

                    <!-- STEP 6: DELIVERED -->
                    <div class="tracking-step 
                        <c:choose>
                            <c:when test="${isCancelled && statusIndex == 5}">cancelled</c:when>
                            <c:when test="${statusIndex == 5 && !isCancelled}">active</c:when>
                            <c:when test="${statusIndex > 5}">completed</c:when>
                            <c:otherwise>upcoming</c:otherwise>
                        </c:choose>">
                        <div class="step-icon-circle">
                            <i class="fa-solid fa-house-chimney-check"></i>
                        </div>
                        <div class="step-label">Delivered</div>
                    </div>
                </div>
            </div>

            <div class="tracking-details-grid">
                
                <!-- Shipment Summary Info Card -->
                <div class="info-card">
                    <h3>Shipment Details</h3>
                    <div class="info-row">
                        <span class="label">Courier Partner</span>
                        <span class="val">${not empty courierPartner ? courierPartner : 'Assigning partner...'}</span>
                    </div>
                    <div class="info-row">
                        <span class="label">Tracking Number</span>
                        <span class="val">${not empty trackingNumber ? trackingNumber : 'Pending'}</span>
                    </div>
                    <div class="info-row">
                        <span class="label">Estimated Delivery</span>
                        <span class="val">
                            <c:choose>
                                <c:when test="${not empty estimatedDeliveryDate}">
                                    <fmt:formatDate value="${estimatedDeliveryDate}" pattern="dd MMM yyyy" />
                                </c:when>
                                <c:otherwise>Pending status transition</c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <div class="info-row">
                        <span class="label">Warehouse Dispatch</span>
                        <span class="val">${not empty order.warehouse ? order.warehouse : 'Bangalore Fulfillment Center'}</span>
                    </div>
                    <div class="info-row">
                        <span class="label">Current Location</span>
                        <span class="val">
                            <c:choose>
                                <c:when test="${not empty trackingHistory}">
                                    <c:set var="latestLocation" value="Processing Fulfillment Hub" />
                                    <c:forEach var="evt" items="${trackingHistory}">
                                        <c:if test="${not empty evt.location}">
                                            <c:set var="latestLocation" value="${evt.location}" />
                                        </c:if>
                                    </c:forEach>
                                    <c:out value="${latestLocation}" />
                                </c:when>
                                <c:otherwise>Processing Fulfillment Hub</c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <div class="info-row" style="margin-top: 15px; border-top: 1px dashed #e2e8f0; padding-top: 15px;">
                        <span class="label">Delivery Address</span>
                        <span class="val" style="text-align: right; max-width: 60%;">${order.deliveryAddress}</span>
                    </div>
                </div>

                <!-- Tracking Logs/History Info Card -->
                <div class="info-card">
                    <h3>Tracking History</h3>
                    <div class="history-timeline">
                        <c:forEach var="event" items="${trackingHistory}" varStatus="status">
                            <div class="history-item 
                                <c:choose>
                                    <c:when test="${status.last && currentStatus == 'CANCELLED'}">cancelled</c:when>
                                    <c:when test="${status.last}">latest</c:when>
                                    <c:otherwise>completed</c:otherwise>
                                </c:choose>">
                                <div class="history-meta">
                                    <span class="history-status">${event.status}</span>
                                    <span class="history-time">
                                        <fmt:formatDate value="${event.updatedAt}" pattern="dd MMM, hh:mm a" />
                                    </span>
                                </div>
                                <p class="history-desc">${event.description}</p>
                                <c:if test="${not empty event.location}">
                                    <div class="history-loc"><i class="fa-solid fa-location-dot" style="color: #cbd5e1; margin-right: 4px;"></i> ${event.location}</div>
                                </c:if>
                            </div>
                        </c:forEach>
                        <c:if test="${empty trackingHistory}">
                            <p style="color: #94a3b8; font-style: italic; padding: 20px 0;">No tracking details logged yet.</p>
                        </c:if>
                    </div>
                </div>

            </div>

            <div style="text-align: center; margin-top: 20px;">
                <a href="${pageContext.request.contextPath}/orders" class="btn-secondary">
                    <i class="fa-solid fa-arrow-left"></i> View All Orders
                </a>
            </div>

        </div>
    </div>

    <!-- Include Footer Component -->
    <jsp:include page="partials/footer.jsp" />

    <script src="${pageContext.request.contextPath}/assets/js/tracking.js"></script>
</body>
</html>
