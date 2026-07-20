<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>HiDrip - Forgot Password</title>

<!-- GLOBAL CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
<!-- PAGE CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/login.css">
<!-- FONT AWESOME -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>

<body>
<jsp:include page="partials/navbar.jsp" />

<style>
/* Premium Forgot Password Styles */
.login-banner-premium {
    background: linear-gradient(135deg, #6b21a8, #4f46e5);
    padding: 60px 40px;
    color: white;
    display: flex;
    flex-direction: column;
    justify-content: center;
    position: relative;
    overflow: hidden;
    border-radius: 20px 0 0 20px;
}
@media (max-width: 768px) {
    .login-banner-premium {
        border-radius: 20px 20px 0 0;
        padding: 40px 20px;
    }
}
.login-banner-premium::before {
    content: '';
    position: absolute;
    top: -50%; left: -50%; width: 200%; height: 200%;
    background: radial-gradient(circle, rgba(255,255,255,0.05) 0%, transparent 60%);
    animation: rotateBg 30s linear infinite;
    pointer-events: none;
}
@keyframes rotateBg {
    from { transform: rotate(0deg); }
    to { transform: rotate(360deg); }
}
.floating-icon {
    font-size: 56px;
    color: rgba(255,255,255,0.9);
    margin-bottom: 24px;
    animation: float 6s ease-in-out infinite;
    z-index: 1;
}
@keyframes float {
    0% { transform: translateY(0px); }
    50% { transform: translateY(-15px); }
    100% { transform: translateY(0px); }
}
.banner-content {
    z-index: 1;
}
.banner-content h1 {
    font-size: 32px;
    font-weight: 700;
    margin-bottom: 16px;
    font-family: 'Outfit', sans-serif;
}
.banner-content p {
    font-size: 16px;
    line-height: 1.6;
    margin-bottom: 30px;
    color: rgba(255,255,255,0.85);
}
.feature-list {
    list-style: none;
    padding: 0;
    margin: 0;
}
.feature-list li {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    font-size: 15px;
    color: rgba(255,255,255,0.95);
    font-weight: 500;
}
.feature-list li i {
    color: #4ade80;
    margin-right: 12px;
    font-size: 18px;
}

/* Form Styles */
.premium-input-group {
    position: relative;
    margin-bottom: 25px;
}
.premium-input-group i {
    position: absolute;
    left: 16px;
    top: 42px;
    color: #94a3b8;
    transition: color 0.3s ease;
}
.premium-input {
    width: 100%;
    padding: 14px 20px 14px 45px;
    border-radius: 12px;
    border: 2px solid #e2e8f0;
    font-size: 15px;
    outline: none;
    transition: all 0.3s ease;
    box-sizing: border-box;
    background-color: #f8fafc;
}
.premium-input:focus {
    border-color: #7c3aed;
    background-color: #ffffff;
    box-shadow: 0 0 0 4px rgba(124, 58, 237, 0.1);
}
.premium-input-group:focus-within i {
    color: #7c3aed;
}
.premium-btn {
    width: 100%;
    padding: 14px;
    background: linear-gradient(135deg, #7c3aed, #4f46e5);
    color: white;
    border: none;
    border-radius: 12px;
    font-size: 16px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 8px;
}
.premium-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 20px rgba(124, 58, 237, 0.2);
}
.premium-btn:disabled {
    background: #cbd5e1;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
}
.premium-alert-success {
    background: #f0fdf4;
    border-left: 4px solid #22c55e;
    color: #166534;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 25px;
    display: flex;
    align-items: flex-start;
    gap: 12px;
    box-shadow: 0 2px 5px rgba(0,0,0,0.02);
}
.premium-alert-error {
    background: #fef2f2;
    border-left: 4px solid #ef4444;
    color: #991b1b;
    padding: 16px;
    border-radius: 8px;
    margin-bottom: 25px;
    display: flex;
    align-items: center;
    gap: 12px;
    box-shadow: 0 2px 5px rgba(0,0,0,0.02);
}
</style>

<section class="login-section">
    <div class="login-container" style="border-radius: 20px; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.1);">
        <!-- LEFT SIDE - PREMIUM REDESIGN -->
        <div class="login-banner-premium">
            <i class="fa-solid fa-shield-halved floating-icon"></i>
            <div class="banner-content">
                <h1>Secure Password Recovery</h1>
                <p>Recover your account securely in just a few simple steps. Your privacy and account security remain fully protected.</p>
                <ul class="feature-list">
                    <li><i class="fa-solid fa-circle-check"></i> Secure Email Verification</li>
                    <li><i class="fa-solid fa-circle-check"></i> Bank-Level Protection</li>
                    <li><i class="fa-solid fa-circle-check"></i> Fast Password Recovery</li>
                    <li><i class="fa-solid fa-circle-check"></i> Privacy Protected</li>
                </ul>
            </div>
        </div>

        <!-- RIGHT SIDE -->
        <div class="login-form-container" style="padding: 50px 40px;">
            <h2 style="font-size: 28px; font-weight: 700; margin-bottom: 30px; color: #1e293b;">Forgot Password</h2>

            <!-- MESSAGES -->
            <%
            String errorMessage = (String) request.getAttribute("errorMessage");
            String successMessage = (String) request.getAttribute("successMessage");
            if (errorMessage != null) {
            %>
            <div class="premium-alert-error">
                <i class="fa-solid fa-triangle-exclamation" style="font-size: 18px; margin-top: 2px;"></i>
                <div style="font-size: 14px; font-weight: 500;">
                    <%= com.hidrip.util.XSSUtils.escapeHtml(errorMessage) %>
                </div>
            </div>
            <%
            }
            if (successMessage != null) {
            %>
            <div class="premium-alert-success">
                <i class="fa-solid fa-circle-check" style="font-size: 20px; color: #22c55e;"></i>
                <div>
                    <h4 style="margin: 0 0 4px 0; font-size: 15px; font-weight: 700;">Check your inbox!</h4>
                    <p style="margin: 0; font-size: 14px; line-height: 1.5; color: #15803d;">
                        If an account exists for this email address, we've sent a secure password reset link. <br><br>
                        <span style="font-weight: 500;">Please also check your Spam or Promotions folder.</span>
                    </p>
                </div>
            </div>
            <%
            }
            %>

            <!-- FORGOT PASSWORD FORM -->
            <form action="${pageContext.request.contextPath}/forgot-password" method="post" onsubmit="showLoading()">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

                <!-- EMAIL -->
                <div class="premium-input-group">
                    <label for="emailInput" style="display: block; margin-bottom: 8px; font-weight: 600; font-size: 14px; color: #334155;">Email Address</label>
                    <i class="fa-regular fa-envelope"></i>
                    <input type="email" id="emailInput" name="email" class="premium-input" placeholder="Enter your registered email" required>
                </div>

                <!-- SUBMIT BUTTON -->
                <button type="submit" id="submitBtn" class="premium-btn">
                    <span>Send Reset Link</span>
                    <i class="fa-solid fa-arrow-right" id="submitIcon"></i>
                </button>
                
                <!-- BACK TO LOGIN LINK -->
                <p style="text-align: center; margin-top: 30px; font-size: 15px; color: #64748b; font-weight: 500;">
                    Remember your password?
                    <a href="${pageContext.request.contextPath}/login" style="color: #7c3aed; text-decoration: none; font-weight: 700; margin-left: 5px; transition: color 0.2s;">Login here</a>
                </p>
            </form>
        </div>
    </div>
</section>

<jsp:include page="partials/footer.jsp" />

<script>
function showLoading() {
    var btn = document.getElementById("submitBtn");
    var icon = document.getElementById("submitIcon");
    
    // Change button appearance
    btn.disabled = true;
    btn.style.opacity = "0.8";
    
    // Change text and icon
    btn.querySelector("span").innerText = "Sending link...";
    icon.className = "fa-solid fa-spinner fa-spin";
}
</script>
</body>
</html>
