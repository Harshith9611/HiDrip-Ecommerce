<%@ page language="java"
contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.ProductReview" %>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Admin Reviews Moderation</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-users.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>

<body>

<div class="admin-layout">

    <!-- SIDEBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- MAIN -->
    <main class="admin-main">

        <div class="topbar">
            <h1>Manage Product Reviews</h1>
        </div>

        <%
        String success = (String) session.getAttribute("reviewMsg");
        String error = (String) session.getAttribute("reviewError");
        if(success != null) {
            session.removeAttribute("reviewMsg");
        %>
            <div style="padding: 15px; background: #e8f5e9; color: #2e7d32; border-radius: 8px; margin-bottom: 20px; font-weight: bold; border: 1px solid #c8e6c9;">
                <%= success %>
            </div>
        <% } %>
        <%
        if(error != null) {
            session.removeAttribute("reviewError");
        %>
            <div style="padding: 15px; background: #ffebee; color: #c62828; border-radius: 8px; margin-bottom: 20px; font-weight: bold; border: 1px solid #ffcdd2;">
                <%= error %>
            </div>
        <% } %>

        <table class="users-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Product</th>
                    <th>Reviewer</th>
                    <th>Rating</th>
                    <th>Title & Text</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>

            <tbody>
            <%
            List<ProductReview> reviews = (List<ProductReview>) request.getAttribute("reviews");
            if (reviews != null && !reviews.isEmpty()) {
                for (ProductReview r : reviews) {
            %>
                <tr>
                    <td><%= r.getReviewId() %></td>
                    <td><strong><%= r.getProductName() %></strong><br><span style="font-size: 12px; color: #888;">(Prod ID: <%= r.getProductId() %>)</span></td>
                    <td>
                        <strong><%= r.getReviewerName() %></strong><br>
                        <% if(r.isVerifiedPurchase()) { %>
                            <span style="font-size: 11px; background: #e8f5e9; color: #2e7d32; padding: 2px 6px; border-radius: 4px; font-weight: bold; display: inline-block; margin-top: 4px;">Verified Purchaser</span>
                        <% } %>
                    </td>
                    <td>
                        <span style="color: #ffb300; display: inline-block; white-space: nowrap;">
                            <% for(int i=1; i<=5; i++) { %>
                                <i class="<%= i <= r.getRating() ? "fa-solid" : "fa-regular" %> fa-star"></i>
                            <% } %>
                        </span>
                        <br><span style="font-size: 12px; color: #666;">(<%= r.getRating() %> / 5)</span>
                    </td>
                    <td>
                        <strong style="font-size: 15px; color: #111;"><%= r.getReviewTitle() %></strong><br>
                        <p style="font-size: 13px; color: #555; margin-top: 4px; max-width: 400px; line-height: 1.4; word-wrap: break-word; white-space: normal;"><%= r.getReviewText() %></p>
                    </td>
                    <td>
                        <% if (r.isActive()) { %>
                            <span style="background: #e8f5e9; color: #2e7d32; padding: 5px 12px; border-radius: 12px; font-weight: bold; font-size: 12px; display: inline-block;">Active</span>
                        <% } else { %>
                            <span style="background: #ffebee; color: #c62828; padding: 5px 12px; border-radius: 12px; font-weight: bold; font-size: 12px; display: inline-block;">Hidden</span>
                        <% } %>
                    </td>
                    <td>
                        <form action="${pageContext.request.contextPath}/admin/reviews" method="post" style="display:inline;">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="reviewId" value="<%= r.getReviewId() %>">
                            <% if (r.isActive()) { %>
                                <input type="hidden" name="action" value="hide">
                                <button type="submit" style="background: #EF4444; color: white; border: none; padding: 8px 14px; border-radius: 8px; cursor: pointer; font-weight: 600; font-size: 13px; transition: 0.2s;">Hide</button>
                            <% } else { %>
                                <input type="hidden" name="action" value="restore">
                                <button type="submit" style="background: #6C4DF6; color: white; border: none; padding: 8px 14px; border-radius: 8px; cursor: pointer; font-weight: 600; font-size: 13px; transition: 0.2s;">Restore</button>
                            <% } %>
                        </form>
                    </td>
                </tr>
            <%
                }
            } else {
            %>
                <tr>
                    <td colspan="7" style="text-align: center; padding: 30px; color: #666; font-weight: 600;">No product reviews found.</td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </main>
</div>

</body>
</html>
