<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Order Successful | HiDrip</title>
    <!-- CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/order-success.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" />
</head>
<body>

    <!-- NAVBAR -->
    <header class="navbar">
        <div class="navbar-container">
            <div class="logo">
                <a href="${pageContext.request.contextPath}/">HiDrip</a>
            </div>
            <nav class="nav-links">
                <a href="${pageContext.request.contextPath}/"> Home </a>
                <a href="${pageContext.request.contextPath}/products"> Products </a>
                <a href="${pageContext.request.contextPath}/orders"> Orders </a>
                <a href="${pageContext.request.contextPath}/profile"> Profile </a>
                <a href="${pageContext.request.contextPath}/wishlist"> Wishlist </a>
                <a href="${pageContext.request.contextPath}/cart"> Cart </a>
                <%
                com.hidrip.model.User loggedUser = (com.hidrip.model.User) session.getAttribute("loggedInUser");
                if (loggedUser != null) {
                %>
                <span class="welcome-user"> Hi, <%= com.hidrip.util.XSSUtils.escapeHtml(loggedUser.getFullName()) %> </span>
                <a href="${pageContext.request.contextPath}/logout" class="logout-btn"> Logout </a>
                <% } %>
            </nav>
        </div>
    </header>

    <!-- SUCCESS CONTENT -->
    <div class="success-container container section">
        <div class="success-card fade-in-up">
            
            <div class="animation-container">
                <div class="success-checkmark">
                    <div class="check-icon">
                        <span class="icon-line line-tip"></span>
                        <span class="icon-line line-long"></span>
                        <div class="icon-circle"></div>
                        <div class="icon-fix"></div>
                    </div>
                </div>
            </div>

            <h1 class="success-title">Order Placed Successfully!</h1>
            <p class="success-subtitle">Thank you for shopping with HiDrip. Your premium fashion items are on their way.</p>
            
            <div class="success-actions">
                <a href="${pageContext.request.contextPath}/orders" class="primary-btn">View Orders</a>
                <a href="${pageContext.request.contextPath}/products" class="secondary-btn">Continue Shopping</a>
            </div>
        </div>
    </div>

</body>
</html>
