<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.Order" %>
<%@ page import="com.hidrip.util.AdminAnalyticsHelper" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    List<Order> recentOrders = (List<Order>) request.getAttribute("recentOrders");
    List<AdminAnalyticsHelper.LowStockProduct> lowStockProducts = (List<AdminAnalyticsHelper.LowStockProduct>) request.getAttribute("lowStockProducts");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip Admin - Executive Summary</title>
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
        .dashboard-cards-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }
        .dashboard-card-new {
            background: white;
            border-radius: 12px;
            padding: 20px;
            box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
            display: flex;
            justify-content: space-between;
            align-items: center;
            border: 1px solid #f1f5f9;
        }
        .dashboard-card-new h3 {
            font-size: 11px;
            color: #64748b;
            margin-bottom: 8px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }
        .dashboard-card-new h2 {
            font-size: 22px;
            color: #0f172a;
            font-weight: 700;
        }
        .dashboard-card-new i {
            font-size: 22px;
            color: #7c3aed;
            background: #f5f3ff;
            padding: 10px;
            border-radius: 10px;
        }
        .quick-actions-panel {
            background: white;
            border-radius: 16px;
            padding: 24px;
            box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
            border: 1px solid #f1f5f9;
            margin-bottom: 30px;
        }
        .quick-actions-panel h2 {
            font-size: 16px;
            color: #0f172a;
            margin-bottom: 15px;
            font-weight: 600;
        }
        .quick-actions-buttons {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 15px;
        }
        .action-btn {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 15px;
            border-radius: 10px;
            background: #f8fafc;
            color: #334155;
            text-decoration: none;
            font-size: 14px;
            font-weight: 500;
            border: 1px solid #e2e8f0;
            transition: all 0.2s ease;
        }
        .action-btn:hover {
            background: #7c3aed;
            color: white;
            border-color: #7c3aed;
            transform: translateY(-2px);
        }
        .action-btn i {
            font-size: 18px;
        }
        .lists-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 25px;
            margin-bottom: 30px;
        }
        @media(max-width: 768px) {
            .lists-grid {
                grid-template-columns: 1fr;
            }
        }
        .list-card {
            background: white;
            border-radius: 16px;
            padding: 24px;
            box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
            border: 1px solid #f1f5f9;
        }
        .list-card h2 {
            font-size: 16px;
            color: #0f172a;
            margin-bottom: 15px;
            font-weight: 600;
            border-bottom: 1px solid #f1f5f9;
            padding-bottom: 10px;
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
        .badge {
            padding: 4px 8px;
            border-radius: 20px;
            font-size: 11px;
            font-weight: 600;
        }
        .badge-low { background: #fef2f2; color: #991b1b; }
        .badge-ok { background: #f0fdf4; color: #166534; }
    </style>
</head>
<body>

<div class="admin-layout">
    <!-- SIDEBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- MAIN CONTENT -->
    <main class="admin-main">
        <div class="admin-topbar" style="margin-bottom: 25px;">
            <h1 style="font-size: 26px; font-weight: 700; color: #0f172a;">Executive Summary</h1>
            <p style="color: #64748b; font-size: 14px;">Store overview, core metrics, and live AJAX updates.</p>
        </div>

        <!-- 9 KPI SUMMARY CARDS (WITH AJAX Live IDs) -->
        <div class="dashboard-cards-grid">
            <div class="dashboard-card-new">
                <div>
                    <h3>Total Users</h3>
                    <h2 id="kpi-users">${totalUsers}</h2>
                </div>
                <i class="fa-solid fa-users"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Total Products</h3>
                    <h2 id="kpi-products">${totalProducts}</h2>
                </div>
                <i class="fa-solid fa-box"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Total Orders</h3>
                    <h2 id="kpi-orders">${totalOrders}</h2>
                </div>
                <i class="fa-solid fa-cart-shopping"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Store Revenue</h3>
                    <h2 id="kpi-revenue">₹${totalRevenue}</h2>
                </div>
                <i class="fa-solid fa-indian-rupee-sign"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Today's Orders</h3>
                    <h2 id="kpi-today-orders">${todayOrders}</h2>
                </div>
                <i class="fa-solid fa-calendar-day"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Today's Revenue</h3>
                    <h2 id="kpi-today-revenue">₹${todayRevenue}</h2>
                </div>
                <i class="fa-solid fa-money-bill-wave"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Pending Orders</h3>
                    <h2 id="kpi-pending-orders">${pendingOrders}</h2>
                </div>
                <i class="fa-solid fa-clock"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Delivered Orders</h3>
                    <h2 id="kpi-delivered-orders">${deliveredOrders}</h2>
                </div>
                <i class="fa-solid fa-circle-check"></i>
            </div>
            <div class="dashboard-card-new">
                <div>
                    <h3>Avg Order Value</h3>
                    <h2 id="kpi-aov">₹<%= String.format("%.2f", request.getAttribute("aov")) %></h2>
                </div>
                <i class="fa-solid fa-scale-balanced"></i>
            </div>
        </div>

        <!-- NOTIFICATION CENTER & ACTIVITY TIMELINE ROW -->
        <div class="lists-grid">
            <!-- Notification Center -->
            <div class="list-card">
                <h2>Operational Notifications</h2>
                <div style="display: flex; flex-direction: column; gap: 12px; margin-top: 10px;">
                    <% 
                    List<AdminAnalyticsHelper.AdminNotification> notifications = (List<AdminAnalyticsHelper.AdminNotification>) request.getAttribute("notifications");
                    if (notifications != null && !notifications.isEmpty()) {
                        for (AdminAnalyticsHelper.AdminNotification note : notifications) {
                    %>
                        <div style="display: flex; align-items: center; justify-content: space-between; padding: 10px 12px; border-radius: 8px; background: #fffbeb; border: 1px solid #fef3c7;">
                            <div style="display: flex; align-items: center; gap: 10px;">
                                <i class="fa-solid fa-circle-exclamation" style="color: #d97706; font-size: 15px;"></i>
                                <span style="font-size: 12px; font-weight: 500; color: #78350f;"><%= note.getMessage() %></span>
                            </div>
                            <a href="${pageContext.request.contextPath}<%= note.getLink() %>" style="font-size: 11px; color: #d97706; text-decoration: none; font-weight: 600;">Resolve &rarr;</a>
                        </div>
                    <% 
                        }
                    } else {
                    %>
                        <div style="text-align: center; color: #94a3b8; font-size: 12px; padding: 15px 0;">All systems functioning correctly. No warnings.</div>
                    <% } %>
                </div>
            </div>

            <!-- Activity Timeline -->
            <div class="list-card">
                <h2>Recent Activity Timeline</h2>
                <div style="display: flex; flex-direction: column; gap: 16px; margin-top: 15px; border-left: 2px solid #f1f5f9; padding-left: 20px; margin-left: 10px;">
                    <% 
                    List<AdminAnalyticsHelper.AdminActivity> timeline = (List<AdminAnalyticsHelper.AdminActivity>) request.getAttribute("activityTimeline");
                    if (timeline != null && !timeline.isEmpty()) {
                        for (AdminAnalyticsHelper.AdminActivity act : timeline) {
                    %>
                        <div style="position: relative;">
                            <div style="position: absolute; left: -26px; top: 4px; width: 10px; height: 10px; border-radius: 50%; background: #7c3aed; border: 2px solid white;"></div>
                            <div style="display: flex; justify-content: space-between; align-items: flex-start;">
                                <div>
                                    <strong style="font-size: 12px; color: #0f172a;"><%= act.getTitle() %></strong>
                                    <p style="font-size: 11px; color: #475569; margin: 4px 0 0 0;"><%= act.getDetail() %></p>
                                </div>
                                <span style="font-size: 10px; color: #94a3b8;"><%= act.getTimestamp().substring(0, 16) %></span>
                            </div>
                        </div>
                    <% 
                        }
                    } else {
                    %>
                        <div style="text-align: center; color: #94a3b8; font-size: 12px;">No activity logs recorded.</div>
                    <% } %>
                </div>
            </div>
        </div>

        <!-- QUICK ACTION BUTTONS -->
        <div class="quick-actions-panel">
            <h2>Quick Actions</h2>
            <div class="quick-actions-buttons">
                <a href="${pageContext.request.contextPath}/admin/products" class="action-btn">
                    <i class="fa-solid fa-plus-circle"></i>
                    Add Product
                </a>
                <a href="${pageContext.request.contextPath}/admin/orders" class="action-btn">
                    <i class="fa-solid fa-sliders"></i>
                    Manage Orders
                </a>
                <a href="${pageContext.request.contextPath}/admin/coupons" class="action-btn">
                    <i class="fa-solid fa-percent"></i>
                    Manage Coupons
                </a>
                <a href="${pageContext.request.contextPath}/admin/users" class="action-btn">
                    <i class="fa-solid fa-user-gear"></i>
                    Manage Users
                </a>
            </div>
        </div>

        <!-- TWO MAIN TABLES -->
        <div class="lists-grid">
            <!-- Recent Orders -->
            <div class="list-card">
                <h2>Recent Customer Transactions</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Order ID</th>
                            <th>Grand Total</th>
                            <th>Fulfillment Status</th>
                            <th>Order Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (recentOrders != null) { %>
                            <% for (Order order : recentOrders) { %>
                                <tr>
                                    <td>#<%= order.getOrderId() %></td>
                                    <td>₹<%= order.getTotalAmount() %></td>
                                    <td><span style="font-size: 11px; font-weight: 600; text-transform: uppercase; color: #7c3aed;"><%= order.getOrderStatus() %></span></td>
                                    <td><%= order.getOrderDate() %></td>
                                </tr>
                            <% } %>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <!-- Low Stock Products -->
            <div class="list-card">
                <h2>Simulated Stock Monitor</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Product</th>
                            <th>Brand</th>
                            <th>Remaining Stock</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (lowStockProducts != null && !lowStockProducts.isEmpty()) { %>
                            <% for (AdminAnalyticsHelper.LowStockProduct item : lowStockProducts) { %>
                                <tr>
                                    <td><%= item.getName() %></td>
                                    <td><%= item.getBrand() %></td>
                                    <td><%= item.getStockLeft() %> left</td>
                                    <td>
                                        <% if (item.getStockLeft() < 4) { %>
                                            <span class="badge badge-low">Low Stock</span>
                                        <% } else { %>
                                            <span class="badge badge-ok">In Stock</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <% } %>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<!-- AJAX Live KPI Refresh script -->
<script>
    function refreshKPIs() {
        fetch('${pageContext.request.contextPath}/admin/dashboard?ajax=true')
            .then(response => response.json())
            .then(data => {
                document.getElementById('kpi-users').innerText = data.totalUsers;
                document.getElementById('kpi-products').innerText = data.totalProducts;
                document.getElementById('kpi-orders').innerText = data.totalOrders;
                document.getElementById('kpi-revenue').innerText = '₹' + data.totalRevenue.toFixed(2);
                document.getElementById('kpi-today-orders').innerText = data.todayOrders;
                document.getElementById('kpi-today-revenue').innerText = '₹' + data.todayRevenue.toFixed(2);
                document.getElementById('kpi-pending-orders').innerText = data.pendingOrders;
                document.getElementById('kpi-delivered-orders').innerText = data.deliveredOrders;
                document.getElementById('kpi-aov').innerText = '₹' + data.aov.toFixed(2);
                console.log("[AJAX Live Update] KPI cards updated successfully.");
            })
            .catch(error => console.error("Error refreshing KPIs:", error));
    }
    // Refresh every 30 seconds
    setInterval(refreshKPIs, 30000);
</script>

</body>
</html>
