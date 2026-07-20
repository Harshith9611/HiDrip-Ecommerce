<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>
<%
String currentPath = request.getRequestURI();
%>
<aside class="admin-sidebar">
    <h2 class="admin-logo">
        HiDrip Admin
    </h2>
    
    <!-- Integrated Admin Global Search Bar -->
    <form action="${pageContext.request.contextPath}/admin/search" method="get" style="padding: 10px 15px; margin-bottom: 10px;">
        <div style="position: relative; display: flex; align-items: center;">
            <input type="text" name="query" placeholder="Global Search..." required
                   style="width: 100%; padding: 8px 10px 8px 30px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.15); background: rgba(255,255,255,0.05); color: white; font-size: 13px; outline: none;">
            <i class="fa-solid fa-magnifying-glass" style="position: absolute; left: 10px; color: rgba(255,255,255,0.4); font-size: 13px;"></i>
        </div>
    </form>

    <nav class="admin-nav">
        <a href="${pageContext.request.contextPath}/admin/dashboard" 
           class="<%= currentPath.contains("/admin/dashboard") ? "active" : "" %>">
            <i class="fa-solid fa-chart-line"></i>
            Dashboard
        </a>
        <a href="${pageContext.request.contextPath}/admin/analytics" 
           class="<%= currentPath.contains("/admin/analytics") ? "active" : "" %>">
            <i class="fa-solid fa-chart-pie"></i>
            Analytics
        </a>
        <div class="nav-divider" style="margin: 10px 0; border-top: 1px solid rgba(255,255,255,0.08);"></div>
        
        <a href="${pageContext.request.contextPath}/admin/products"
           class="<%= (currentPath.contains("/admin/products") || currentPath.contains("/admin/add-product") || currentPath.contains("/admin/edit-product")) ? "active" : "" %>">
            <i class="fa-solid fa-box"></i>
            Products
        </a>
        <a href="${pageContext.request.contextPath}/admin/orders"
           class="<%= currentPath.contains("/admin/orders") ? "active" : "" %>">
            <i class="fa-solid fa-cart-shopping"></i>
            Orders
        </a>
        <a href="${pageContext.request.contextPath}/admin/users"
           class="<%= currentPath.contains("/admin/users") ? "active" : "" %>">
            <i class="fa-solid fa-users"></i>
            Users
        </a>
        <a href="${pageContext.request.contextPath}/admin/reviews"
           class="<%= currentPath.contains("/admin/reviews") ? "active" : "" %>">
            <i class="fa-solid fa-comments"></i>
            Reviews
        </a>
        <a href="${pageContext.request.contextPath}/admin/coupons"
           class="<%= currentPath.contains("/admin/coupons") ? "active" : "" %>">
            <i class="fa-solid fa-ticket"></i>
            Coupons
        </a>

        <div class="nav-divider" style="margin: 20px 0; border-top: 1px solid rgba(255,255,255,0.08);"></div>
        <a href="${pageContext.request.contextPath}/home" style="opacity: 0.8;">
            <i class="fa-solid fa-store"></i>
            Back To Store
        </a>
        <a href="${pageContext.request.contextPath}/admin/logout" class="logout-link" style="color: #f87171; opacity: 0.9;">
            <i class="fa-solid fa-right-from-bracket"></i>
            Logout
        </a>
    </nav>
</aside>

<style>
.admin-nav a.active {
    background: #6C4DF6 !important;
    color: #ffffff !important;
}
.admin-nav a.logout-link:hover {
    background: rgba(239, 68, 68, 0.15) !important;
    color: #f87171 !important;
}
</style>
