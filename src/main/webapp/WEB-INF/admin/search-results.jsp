<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.Product" %>
<%@ page import="com.hidrip.model.Order" %>
<%@ page import="com.hidrip.model.User" %>
<%@ page import="com.hidrip.controller.AdminSearchServlet.CouponSearchResult" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    List<Product> products = (List<Product>) request.getAttribute("products");
    List<Order> orders = (List<Order>) request.getAttribute("orders");
    List<User> users = (List<User>) request.getAttribute("users");
    List<CouponSearchResult> coupons = (List<CouponSearchResult>) request.getAttribute("coupons");
    String searchQuery = (String) request.getAttribute("query");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip Admin - Global Search Results</title>
    <!-- CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-dashboard.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <style>
        .admin-layout {
            display: flex;
            min-height: 100vh;
        }
        .admin-main {
            flex: 1;
            padding: 30px;
            background: #f8fafc;
        }
        .results-section {
            background: white;
            border-radius: 16px;
            padding: 24px;
            box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
            border: 1px solid #f1f5f9;
            margin-bottom: 30px;
        }
        .results-section h2 {
            font-size: 16px;
            color: #0f172a;
            margin-bottom: 15px;
            font-weight: 600;
            border-bottom: 1px solid #f1f5f9;
            padding-bottom: 10px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .results-section h2 span {
            font-size: 12px;
            font-weight: 500;
            background: #f1f5f9;
            color: #475569;
            padding: 4px 8px;
            border-radius: 20px;
        }
        .analytics-table {
            width: 100%;
            border-collapse: collapse;
        }
        .analytics-table th, .analytics-table td {
            text-align: left;
            padding: 10px;
            font-size: 13px;
            border-bottom: 1px solid #f1f5f9;
        }
        .analytics-table th {
            color: #64748b;
            font-weight: 500;
        }
        .analytics-table td {
            color: #334155;
        }
        .action-link {
            color: #7c3aed;
            text-decoration: none;
            font-weight: 600;
        }
        .action-link:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>

<div class="admin-layout">
    <!-- SIDEBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- MAIN CONTENT -->
    <main class="admin-main">
        <div class="admin-topbar" style="margin-bottom: 25px;">
            <h1 style="font-size: 26px; font-weight: 700; color: #0f172a;">Global Search Results</h1>
            <p style="color: #64748b; font-size: 14px;">Showing matched records for query: "<strong><%= searchQuery %></strong>"</p>
        </div>

        <!-- 1. MATCHED PRODUCTS -->
        <div class="results-section">
            <h2>
                Matched Products
                <span><%= products != null ? products.size() : 0 %> matches</span>
            </h2>
            <table class="analytics-table">
                <thead>
                    <tr>
                        <th>Product ID</th>
                        <th>Product Name</th>
                        <th>Brand</th>
                        <th>Price</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (products != null && !products.isEmpty()) { %>
                        <% for (Product p : products) { %>
                            <tr>
                                <td>#<%= p.getProductId() %></td>
                                <td><%= p.getProductName() %></td>
                                <td><%= p.getBrand() %></td>
                                <td>₹<%= p.getPrice() %></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/products?productId=<%= p.getProductId() %>" class="action-link">View in Portal</a>
                                </td>
                            </tr>
                        <% } %>
                    <% } else { %>
                        <tr><td colspan="5" style="text-align: center; color: #94a3b8;">No matching products found.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <!-- 2. MATCHED ORDERS -->
        <div class="results-section">
            <h2>
                Matched Orders
                <span><%= orders != null ? orders.size() : 0 %> matches</span>
            </h2>
            <table class="analytics-table">
                <thead>
                    <tr>
                        <th>Order ID</th>
                        <th>User ID</th>
                        <th>Grand Total</th>
                        <th>Fulfillment Status</th>
                        <th>Order Date</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (orders != null && !orders.isEmpty()) { %>
                        <% for (Order o : orders) { %>
                            <tr>
                                <td>#<%= o.getOrderId() %></td>
                                <td>User_<%= o.getUserId() %></td>
                                <td>₹<%= o.getTotalAmount() %></td>
                                <td><span style="font-size: 11px; font-weight: 600; text-transform: uppercase; color: #7c3aed;"><%= o.getOrderStatus() %></span></td>
                                <td><%= o.getOrderDate() %></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/orders" class="action-link">Manage Order</a>
                                </td>
                            </tr>
                        <% } %>
                    <% } else { %>
                        <tr><td colspan="6" style="text-align: center; color: #94a3b8;">No matching orders found.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <!-- 3. MATCHED USERS -->
        <div class="results-section">
            <h2>
                Matched Users
                <span><%= users != null ? users.size() : 0 %> matches</span>
            </h2>
            <table class="analytics-table">
                <thead>
                    <tr>
                        <th>User ID</th>
                        <th>Customer Name</th>
                        <th>Email</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (users != null && !users.isEmpty()) { %>
                        <% for (User u : users) { %>
                            <tr>
                                <td>#<%= u.getUserId() %></td>
                                <td><%= u.getFullName() %></td>
                                <td><%= u.getEmail() %></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/users" class="action-link">Manage User</a>
                                </td>
                            </tr>
                        <% } %>
                    <% } else { %>
                        <tr><td colspan="4" style="text-align: center; color: #94a3b8;">No matching users found.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <!-- 4. MATCHED COUPONS -->
        <div class="results-section">
            <h2>
                Matched Coupons
                <span><%= coupons != null ? coupons.size() : 0 %> matches</span>
            </h2>
            <table class="analytics-table">
                <thead>
                    <tr>
                        <th>Coupon ID</th>
                        <th>Coupon Code</th>
                        <th>Coupon Name</th>
                        <th>Discount Value</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (coupons != null && !coupons.isEmpty()) { %>
                        <% for (CouponSearchResult c : coupons) { %>
                            <tr>
                                <td>#<%= c.getId() %></td>
                                <td><strong><%= c.getCode() %></strong></td>
                                <td><%= c.getName() %></td>
                                <td>₹<%= c.getDiscount() %></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/coupons" class="action-link">Manage Coupon</a>
                                </td>
                            </tr>
                        <% } %>
                    <% } else { %>
                        <tr><td colspan="5" style="text-align: center; color: #94a3b8;">No matching coupons found.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </main>
</div>

</body>
</html>
