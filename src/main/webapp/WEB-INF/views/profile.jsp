<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="com.hidrip.model.User" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip - My Profile</title>
    <!-- GLOBAL CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <!-- PAGE CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/profile.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <style>
        .profile-avatar img {
            width: 100%;
            height: 100%;
            border-radius: 50%;
            object-fit: cover;
        }
        .profile-avatar {
            width: 120px;
            height: 120px;
            border-radius: 50%;
            background: #f1f5f9;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 48px;
            color: #64748b;
            margin-bottom: 20px;
            border: 3px solid #7c3aed;
            overflow: hidden;
        }
    </style>
</head>
<body>

    <!-- NAVBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- PROFILE SECTION -->
    <section class="profile-section">
        <div class="container">
            <%
                User user = (User) request.getAttribute("user");
            %>

            <!-- TITLE -->
            <h1 class="profile-title">My Profile</h1>

            <!-- PROFILE CARD -->
            <div class="profile-card">
                <!-- LEFT -->
                <div class="profile-left">
                    <div class="profile-avatar">
                        <% if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) { %>
                            <img src="${pageContext.request.contextPath}/<%= user.getProfileImage() %>" alt="Avatar">
                        <% } else { %>
                            <i class="fa-solid fa-user"></i>
                        <% } %>
                    </div>
                    <h2><%= com.hidrip.util.XSSUtils.escapeHtml(user.getFullName()) %></h2>
                    <p><%= com.hidrip.util.XSSUtils.escapeHtml(user.getEmail()) %></p>
                </div>

                <!-- RIGHT -->
                <div class="profile-right">
                    <%
                        String success = (String) request.getAttribute("successMessage");
                        String error = (String) request.getAttribute("errorMessage");
                    %>

                    <% if (success != null) { %>
                        <div class="success-message"><%= success %></div>
                    <% } %>

                    <% if (error != null) { %>
                        <div class="error-message"><%= error %></div>
                    <% } %>

                    <form action="${pageContext.request.contextPath}/profile" method="post" enctype="multipart/form-data">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

                        <!-- NAME -->
                        <div class="form-group">
                            <label>Full Name</label>
                            <input type="text" name="fullName" value="<%= com.hidrip.util.XSSUtils.escapeHtml(user.getFullName()) %>" required>
                        </div>

                        <!-- EMAIL -->
                        <div class="form-group">
                            <label>Email</label>
                            <input type="email" value="<%= com.hidrip.util.XSSUtils.escapeHtml(user.getEmail()) %>" readonly>
                        </div>

                        <!-- PHONE -->
                        <div class="form-group">
                            <label>Phone</label>
                            <input type="text" name="phone" value="<%= com.hidrip.util.XSSUtils.escapeHtml(user.getPhone() != null ? user.getPhone() : "") %>">
                        </div>

                        <!-- ADDRESS -->
                        <div class="form-group">
                            <label>Address</label>
                            <textarea name="address" required><%= com.hidrip.util.XSSUtils.escapeHtml(user.getAddress() != null ? user.getAddress() : "") %></textarea>
                        </div>

                        <!-- PROFILE PICTURE -->
                        <div class="form-group">
                            <label>Update Avatar</label>
                            <input type="file" name="profileImageFile" accept="image/png, image/jpeg, image/jpg">
                            <span style="font-size: 11px; color: #94a3b8; margin-top: 4px; display: block;">Max limit: 5MB (PNG, JPG, JPEG only)</span>
                        </div>

                        <!-- BUTTON -->
                        <button type="submit" class="update-btn">Update Profile</button>
                    </form>
                </div>
            </div>
        </div>
    </section>

    <!-- FOOTER -->
    <jsp:include page="partials/footer.jsp" />

</body>
</html>