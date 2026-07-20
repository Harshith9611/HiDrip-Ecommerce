<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip - Admin Login</title>
    <!-- GLOBAL CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <!-- PAGE CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin-login.css">
    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>
<body class="admin-login-body">
    <div class="admin-login-wrapper">
        <div class="admin-login-container">
            <div class="admin-branding">
                <i class="fa-solid fa-shield-halved brand-icon"></i>
                <h1>HiDrip Admin</h1>
                <p>Secured Control Panel & Operations</p>
            </div>
            
            <%
            String errorMessage = (String) request.getAttribute("errorMessage");
            if (errorMessage != null) {
            %>
                <div class="admin-error-box">
                    <i class="fa-solid fa-circle-exclamation"></i>
                    <span><%= com.hidrip.util.XSSUtils.escapeHtml(errorMessage) %></span>
                </div>
            <%
            }
            %>

            <form action="${pageContext.request.contextPath}/login" method="post" class="admin-login-form">
                <!-- CSRF Token -->
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <!-- Portal Flag -->
                <input type="hidden" name="portal" value="admin">

                <div class="form-group">
                    <label for="admin-email">Email Address</label>
                    <div class="input-wrapper">
                        <i class="fa-solid fa-envelope field-icon"></i>
                        <input type="email" id="admin-email" name="email" 
                               value="<%= request.getAttribute("email") != null ? com.hidrip.util.XSSUtils.escapeHtml((String)request.getAttribute("email")) : "" %>"
                               placeholder="admin@hidrip.com" required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="admin-password">Password</label>
                    <div class="input-wrapper">
                        <i class="fa-solid fa-lock field-icon"></i>
                        <input type="password" id="admin-password" name="password" placeholder="Enter password" required>
                        <span class="toggle-password" onclick="togglePassword()">
                            <i class="fa-solid fa-eye" id="eyeIcon"></i>
                        </span>
                    </div>
                </div>

                <button type="submit" class="admin-submit-btn">
                    Authenticate Securely
                </button>
            </form>
            <div class="admin-login-footer">
                <a href="${pageContext.request.contextPath}/home" class="back-store-link">
                    <i class="fa-solid fa-arrow-left"></i> Back to Store
                </a>
            </div>
        </div>
    </div>

    <script>
    function togglePassword() {
        const passwordInput = document.getElementById("admin-password");
        const eyeIcon = document.getElementById("eyeIcon");
        if (passwordInput.type === "password") {
            passwordInput.type = "text";
            eyeIcon.classList.remove("fa-eye");
            eyeIcon.classList.add("fa-eye-slash");
        } else {
            passwordInput.type = "password";
            eyeIcon.classList.remove("fa-eye-slash");
            eyeIcon.classList.add("fa-eye");
        }
    }
    </script>
</body>
</html>
