<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.util.AdminAnalyticsHelper" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    List<AdminAnalyticsHelper.ProductSale> topSellingProducts = (List<AdminAnalyticsHelper.ProductSale>) request.getAttribute("topSellingProducts");
    List<AdminAnalyticsHelper.CustomerSpend> topCustomers = (List<AdminAnalyticsHelper.CustomerSpend>) request.getAttribute("topCustomers");
    List<AdminAnalyticsHelper.CouponUsageMetric> couponUsage = (List<AdminAnalyticsHelper.CouponUsageMetric>) request.getAttribute("couponUsage");
    List<AdminAnalyticsHelper.CategoryRevenue> revenueByCategory = (List<AdminAnalyticsHelper.CategoryRevenue>) request.getAttribute("revenueByCategory");
    java.util.Map<String, Integer> paymentDistribution = (java.util.Map<String, Integer>) request.getAttribute("paymentDistribution");

    double[] monthlyRevenue = (double[]) request.getAttribute("monthlyRevenue");
    int[] monthlyOrders = (int[]) request.getAttribute("monthlyOrders");
    int[] customerGrowth = (int[]) request.getAttribute("customerGrowth");
    java.util.Map<String, Integer> statusCounts = (java.util.Map<String, Integer>) request.getAttribute("orderStatusCounts");

    // Serialization of arrays to JS
    StringBuilder revDataStr = new StringBuilder();
    StringBuilder ordDataStr = new StringBuilder();
    StringBuilder growthDataStr = new StringBuilder();
    for (int i = 0; i < 12; i++) {
        revDataStr.append(monthlyRevenue != null ? monthlyRevenue[i] : 0.0).append(i < 11 ? "," : "");
        ordDataStr.append(monthlyOrders != null ? monthlyOrders[i] : 0).append(i < 11 ? "," : "");
        growthDataStr.append(customerGrowth != null ? customerGrowth[i] : 0).append(i < 11 ? "," : "");
    }

    int placed = statusCounts != null && statusCounts.get("PLACED") != null ? statusCounts.get("PLACED") : 0;
    int packed = statusCounts != null && statusCounts.get("PACKED") != null ? statusCounts.get("PACKED") : 0;
    int shipped = statusCounts != null && statusCounts.get("SHIPPED") != null ? statusCounts.get("SHIPPED") : 0;
    int delivered = statusCounts != null && statusCounts.get("DELIVERED") != null ? statusCounts.get("DELIVERED") : 0;
    int cancelled = statusCounts != null && statusCounts.get("CANCELLED") != null ? statusCounts.get("CANCELLED") : 0;
    int confirmed = (statusCounts != null && statusCounts.get("CONFIRMED") != null) ? statusCounts.get("CONFIRMED") : 0;
    int outOfDelivery = (statusCounts != null && statusCounts.get("OUT_FOR_DELIVERY") != null) ? statusCounts.get("OUT_FOR_DELIVERY") : 0;

    // Serialization of Category Revenue
    StringBuilder catLabels = new StringBuilder();
    StringBuilder catValues = new StringBuilder();
    if (revenueByCategory != null) {
        for (int i = 0; i < revenueByCategory.size(); i++) {
            AdminAnalyticsHelper.CategoryRevenue c = revenueByCategory.get(i);
            catLabels.append("'").append(c.getCategoryName().replace("'", "\\'")).append("'").append(i < revenueByCategory.size() - 1 ? "," : "");
            catValues.append(c.getRevenue()).append(i < revenueByCategory.size() - 1 ? "," : "");
        }
    }

    // Serialization of Top Selling Products for Horizontal Bar Chart
    StringBuilder topProdLabels = new StringBuilder();
    StringBuilder topProdValues = new StringBuilder();
    if (topSellingProducts != null) {
        for (int i = 0; i < topSellingProducts.size(); i++) {
            AdminAnalyticsHelper.ProductSale p = topSellingProducts.get(i);
            topProdLabels.append("'").append(p.getName().replace("'", "\\'")).append("'").append(i < topSellingProducts.size() - 1 ? "," : "");
            topProdValues.append(p.getQuantity()).append(i < topSellingProducts.size() - 1 ? "," : "");
        }
    }

    // Serialization of Payment Distribution
    StringBuilder payLabels = new StringBuilder();
    StringBuilder payValues = new StringBuilder();
    if (paymentDistribution != null) {
        int index = 0;
        for (java.util.Map.Entry<String, Integer> entry : paymentDistribution.entrySet()) {
            payLabels.append("'").append(entry.getKey().replace("'", "\\'")).append("'");
            payValues.append(entry.getValue());
            if (index < paymentDistribution.size() - 1) {
                payLabels.append(",");
                payValues.append(",");
            }
            index++;
        }
    }

    String[] monthNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip Admin - Business Intelligence & Reports</title>
    <!-- CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-dashboard.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <!-- CHART.JS -->
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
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
        .charts-row-extended {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 25px;
            margin-bottom: 30px;
        }
        .charts-triple-row {
            display: grid;
            grid-template-columns: 1fr 1fr 1fr;
            gap: 25px;
            margin-bottom: 30px;
        }
        @media(max-width: 1024px) {
            .charts-row-extended, .charts-triple-row {
                grid-template-columns: 1fr;
            }
        }
        .chart-card-new {
            background: white;
            border-radius: 16px;
            padding: 24px;
            box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
            border: 1px solid #f1f5f9;
        }
        .chart-card-new h2 {
            font-size: 15px;
            color: #0f172a;
            margin-bottom: 12px;
            font-weight: 600;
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
            font-size: 15px;
            color: #0f172a;
            margin-bottom: 12px;
            font-weight: 600;
            border-bottom: 1px solid #f1f5f9;
            padding-bottom: 8px;
        }
        .analytics-table {
            width: 100%;
            border-collapse: collapse;
        }
        .analytics-table th, .analytics-table td {
            text-align: left;
            padding: 8px;
            font-size: 12px;
            border-bottom: 1px solid #f1f5f9;
        }
        .analytics-table th {
            color: #64748b;
            font-weight: 500;
        }
        .analytics-table td {
            color: #334155;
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
            <h1 style="font-size: 26px; font-weight: 700; color: #0f172a;">Business Intelligence & Reports</h1>
            <p style="color: #64748b; font-size: 14px;">In-depth analytics, trend charts, and sales breakdowns.</p>
        </div>

        <!-- 2. DATE FILTER & EXPORT ROW -->
        <div style="background: white; border-radius: 12px; padding: 20px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); border: 1px solid #f1f5f9; margin-bottom: 25px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 15px;">
            <form action="${pageContext.request.contextPath}/admin/analytics" method="get" style="display: flex; align-items: center; gap: 15px; flex-wrap: wrap;">
                <label for="range" style="font-size: 13px; font-weight: 600; color: #475569;">Date Filter:</label>
                <select name="range" id="range" onchange="toggleCustomDates(this.value); if(this.value !== 'custom') this.form.submit();"
                        style="padding: 8px 12px; border-radius: 6px; border: 1px solid #cbd5e1; font-size: 13px; background: white; outline: none; min-width: 150px;">
                    <option value="today" <%= "today".equals(request.getAttribute("activeRange")) ? "selected" : "" %>>Today</option>
                    <option value="7days" <%= "7days".equals(request.getAttribute("activeRange")) ? "selected" : "" %>>Last 7 Days</option>
                    <option value="30days" <%= "30days".equals(request.getAttribute("activeRange")) ? "selected" : "" %>>Last 30 Days</option>
                    <option value="90days" <%= "90days".equals(request.getAttribute("activeRange")) ? "selected" : "" %>>Last 90 Days</option>
                    <option value="thisyear" <%= "thisyear".equals(request.getAttribute("activeRange")) ? "selected" : "" %>>This Year</option>
                    <option value="custom" <%= "custom".equals(request.getAttribute("activeRange")) ? "selected" : "" %>>Custom Range</option>
                </select>

                <div id="custom-date-container" style="display: <%= "custom".equals(request.getAttribute("activeRange")) ? "flex" : "none" %>; align-items: center; gap: 10px;">
                    <input type="date" name="startDate" value="<%= request.getAttribute("startDate") != null ? request.getAttribute("startDate") : "" %>" style="padding: 6px 10px; border-radius: 6px; border: 1px solid #cbd5e1; font-size: 13px;">
                    <span style="font-size: 13px; color: #64748b;">to</span>
                    <input type="date" name="endDate" value="<%= request.getAttribute("endDate") != null ? request.getAttribute("endDate") : "" %>" style="padding: 6px 10px; border-radius: 6px; border: 1px solid #cbd5e1; font-size: 13px;">
                    <button type="submit" style="padding: 7px 12px; border-radius: 6px; border: none; background: #7c3aed; color: white; font-weight: 500; font-size: 13px; cursor: pointer;">Apply</button>
                </div>
            </form>

            <!-- Export Buttons -->
            <div style="display: flex; gap: 10px;">
                <a href="${pageContext.request.contextPath}/admin/export?type=pdf&range=<%= request.getAttribute("activeRange") %>&startDate=<%= request.getAttribute("startDate") != null ? request.getAttribute("startDate") : "" %>&endDate=<%= request.getAttribute("endDate") != null ? request.getAttribute("endDate") : "" %>" 
                   style="display: flex; align-items: center; gap: 8px; padding: 8px 14px; border-radius: 6px; background: #ef4444; color: white; text-decoration: none; font-size: 13px; font-weight: 500;">
                    <i class="fa-solid fa-file-pdf"></i> Export PDF
                </a>
                <a href="${pageContext.request.contextPath}/admin/export?type=xls&range=<%= request.getAttribute("activeRange") %>&startDate=<%= request.getAttribute("startDate") != null ? request.getAttribute("startDate") : "" %>&endDate=<%= request.getAttribute("endDate") != null ? request.getAttribute("endDate") : "" %>" 
                   style="display: flex; align-items: center; gap: 8px; padding: 8px 14px; border-radius: 6px; background: #10b981; color: white; text-decoration: none; font-size: 13px; font-weight: 500;">
                    <i class="fa-solid fa-file-excel"></i> Export Excel
                </a>
                <a href="${pageContext.request.contextPath}/admin/export?type=csv&range=<%= request.getAttribute("activeRange") %>&startDate=<%= request.getAttribute("startDate") != null ? request.getAttribute("startDate") : "" %>&endDate=<%= request.getAttribute("endDate") != null ? request.getAttribute("endDate") : "" %>" 
                   style="display: flex; align-items: center; gap: 8px; padding: 8px 14px; border-radius: 6px; background: #3b82f6; color: white; text-decoration: none; font-size: 13px; font-weight: 500;">
                    <i class="fa-solid fa-file-csv"></i> Export CSV
                </a>
            </div>
        </div>

        <!-- CHARTS ROWS -->
        <div class="charts-row-extended">
            <!-- Line Chart: Revenue Trend -->
            <div class="chart-card-new">
                <h2>1. Revenue Trend</h2>
                <div style="height: 250px;"><canvas id="revenueChart"></canvas></div>
            </div>

            <!-- Bar Chart: Monthly Orders -->
            <div class="chart-card-new">
                <h2>2. Monthly Orders</h2>
                <div style="height: 250px;"><canvas id="ordersChart"></canvas></div>
            </div>
        </div>

        <div class="charts-triple-row">
            <!-- Pie Chart: Order Status Breakdown -->
            <div class="chart-card-new">
                <h2>3. Order Status Distribution</h2>
                <div style="height: 250px; display: flex; justify-content: center; align-items: center;"><canvas id="statusChart"></canvas></div>
            </div>

            <!-- Doughnut Chart: Revenue by Category -->
            <div class="chart-card-new">
                <h2>4. Revenue by Category</h2>
                <div style="height: 250px; display: flex; justify-content: center; align-items: center;"><canvas id="categoryChart"></canvas></div>
            </div>

            <!-- Horizontal Bar Chart: Top Selling Products -->
            <div class="chart-card-new">
                <h2>5. Top Selling Products</h2>
                <div style="height: 250px;"><canvas id="topProductsChart"></canvas></div>
            </div>
        </div>

        <div class="charts-row-extended">
            <!-- Doughnut Chart: Payment Distribution -->
            <div class="chart-card-new">
                <h2>6. Payment Method Share</h2>
                <div style="height: 250px; display: flex; justify-content: center; align-items: center;"><canvas id="paymentChart"></canvas></div>
            </div>

            <!-- Line Chart: Customer Growth -->
            <div class="chart-card-new">
                <h2>7. Customer Growth</h2>
                <div style="height: 250px;"><canvas id="growthChart"></canvas></div>
            </div>
        </div>

        <!-- TABLES GRID -->
        <div class="lists-grid">
            <!-- Top Selling Products Table -->
            <div class="list-card">
                <h2>Top Selling Products</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Product Name</th>
                            <th>Brand</th>
                            <th>Qty Sold</th>
                            <th>Total Sales</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (topSellingProducts != null && !topSellingProducts.isEmpty()) { %>
                            <% for (AdminAnalyticsHelper.ProductSale item : topSellingProducts) { %>
                                <tr>
                                    <td><%= item.getName() %></td>
                                    <td><%= item.getBrand() %></td>
                                    <td><%= item.getQuantity() %> units</td>
                                    <td>₹<%= (int)item.getSales() %></td>
                                </tr>
                            <% } %>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <!-- Top Customers Table -->
            <div class="list-card">
                <h2>Top Customers</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Customer Name</th>
                            <th>Email</th>
                            <th>Orders</th>
                            <th>Total Spend</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (topCustomers != null && !topCustomers.isEmpty()) { %>
                            <% for (AdminAnalyticsHelper.CustomerSpend item : topCustomers) { %>
                                <tr>
                                    <td><%= item.getFullName() %></td>
                                    <td><%= item.getEmail() %></td>
                                    <td><%= item.getOrdersCount() %> purchases</td>
                                    <td>₹<%= (int)item.getTotalSpend() %></td>
                                </tr>
                            <% } %>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="lists-grid">
            <!-- Coupon Performance Table -->
            <div class="list-card">
                <h2>Coupon Performance</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Coupon Code</th>
                            <th>Times Used</th>
                            <th>Performance</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (couponUsage != null && !couponUsage.isEmpty()) { %>
                            <% for (AdminAnalyticsHelper.CouponUsageMetric item : couponUsage) { %>
                                <tr>
                                    <td><strong><%= item.getCouponCode() %></strong></td>
                                    <td><%= item.getCount() %> redemptions</td>
                                    <td>High</td>
                                </tr>
                            <% } %>
                        <% } else { %>
                            <tr><td colspan="3" style="text-align: center; color: #94a3b8;">No coupon usage recorded.</td></tr>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <!-- Revenue by Category Table -->
            <div class="list-card">
                <h2>Revenue by Category</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Category</th>
                            <th>Sales Revenue</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (revenueByCategory != null && !revenueByCategory.isEmpty()) { %>
                            <% for (AdminAnalyticsHelper.CategoryRevenue item : revenueByCategory) { %>
                                <tr>
                                    <td><%= item.getCategoryName() %></td>
                                    <td>₹<%= (int)item.getRevenue() %></td>
                                </tr>
                            <% } %>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="lists-grid">
            <!-- Monthly Revenue Table -->
            <div class="list-card">
                <h2>Monthly Revenue</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Month</th>
                            <th>Revenue</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (int i = 0; i < 12; i++) { %>
                            <tr>
                                <td><%= monthNames[i] %></td>
                                <td>₹<%= String.format("%.2f", (monthlyRevenue != null ? monthlyRevenue[i] : 0.0)) %></td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>

            <!-- Monthly Orders Table -->
            <div class="list-card">
                <h2>Monthly Orders</h2>
                <table class="analytics-table">
                    <thead>
                        <tr>
                            <th>Month</th>
                            <th>Orders Placed</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (int i = 0; i < 12; i++) { %>
                            <tr>
                                <td><%= monthNames[i] %></td>
                                <td><%= (monthlyOrders != null ? monthlyOrders[i] : 0) %> orders</td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<!-- Chart Binding Scripts -->
<script>
    const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

    // 1. Revenue Line Chart
    new Chart(document.getElementById('revenueChart'), {
        type: 'line',
        data: {
            labels: months,
            datasets: [{
                label: 'Revenue (₹)',
                data: [<%= revDataStr.toString() %>],
                borderColor: '#7c3aed',
                backgroundColor: 'rgba(124, 58, 237, 0.1)',
                fill: true,
                tension: 0.3,
                borderWidth: 3
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });

    // 2. Orders Bar Chart
    new Chart(document.getElementById('ordersChart'), {
        type: 'bar',
        data: {
            labels: months,
            datasets: [{
                label: 'Orders Count',
                data: [<%= ordDataStr.toString() %>],
                backgroundColor: '#4f46e5',
                borderRadius: 4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });

    // 3. Status Pie Chart
    new Chart(document.getElementById('statusChart'), {
        type: 'pie',
        data: {
            labels: ['Placed', 'Packed', 'Shipped', 'Delivered', 'Cancelled', 'Confirmed', 'Out For Delivery'],
            datasets: [{
                data: [<%= placed %>, <%= packed %>, <%= shipped %>, <%= delivered %>, <%= cancelled %>, <%= confirmed %>, <%= outOfDelivery %>],
                backgroundColor: ['#60a5fa', '#fbbf24', '#a78bfa', '#34d399', '#f87171', '#818cf8', '#fb7185']
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'right' } }
        }
    });

    // 4. Revenue by Category Doughnut Chart
    new Chart(document.getElementById('categoryChart'), {
        type: 'doughnut',
        data: {
            labels: [<%= catLabels.toString() %>],
            datasets: [{
                data: [<%= catValues.toString() %>],
                backgroundColor: ['#7c3aed', '#ec4899', '#f59e0b', '#10b981', '#3b82f6', '#64748b']
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } }
        }
    });

    // 5. Top Products (Units Sold) Horizontal Bar Chart
    new Chart(document.getElementById('topProductsChart'), {
        type: 'bar',
        data: {
            labels: [<%= topProdLabels.toString() %>],
            datasets: [{
                label: 'Units Sold',
                data: [<%= topProdValues.toString() %>],
                backgroundColor: '#f43f5e',
                borderRadius: 4
            }]
        },
        options: {
            indexAxis: 'y',
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { x: { beginAtZero: true } }
        }
    });

    // 6. Payment Method Share
    new Chart(document.getElementById('paymentChart'), {
        type: 'doughnut',
        data: {
            labels: [<%= payLabels.toString() %>],
            datasets: [{
                data: [<%= payValues.toString() %>],
                backgroundColor: ['#10b981', '#3b82f6', '#f59e0b', '#ef4444']
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } }
        }
    });

    // 7. Customer Growth Line Chart
    new Chart(document.getElementById('growthChart'), {
        type: 'line',
        data: {
            labels: months,
            datasets: [{
                label: 'Registered Users',
                data: [<%= growthDataStr.toString() %>],
                borderColor: '#10b981',
                backgroundColor: 'rgba(16, 185, 129, 0.1)',
                fill: true,
                tension: 0.3,
                borderWidth: 3
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });

    function toggleCustomDates(value) {
        const container = document.getElementById('custom-date-container');
        if (value === 'custom') {
            container.style.display = 'flex';
        } else {
            container.style.display = 'none';
        }
    }
</script>

</body>
</html>
