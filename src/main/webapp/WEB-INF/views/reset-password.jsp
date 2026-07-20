<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>HiDrip - Reset Password</title>

<!-- GLOBAL CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
<!-- PAGE CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/login.css">
<!-- FONT AWESOME -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
<style>
/* Security page theme specific overrides */
.reset-banner {
    background: linear-gradient(135deg, #10072b 0%, #1e0d47 50%, #3b1c8c 100%) !important;
    color: white;
    padding: 60px 45px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    position: relative;
    overflow: hidden;
}
.security-feature-list {
    margin-top: 35px;
    display: flex;
    flex-direction: column;
    gap: 20px;
    z-index: 2;
}
.security-feature-item {
    display: flex;
    align-items: flex-start;
    gap: 15px;
}
.security-icon-box {
    width: 42px;
    height: 42px;
    background: rgba(255, 255, 255, 0.08);
    border: 1px solid rgba(255, 255, 255, 0.15);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 16px;
    color: #e9d5ff;
    flex-shrink: 0;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
}
.security-text-box h3 {
    font-size: 15px;
    font-weight: 700;
    color: #ffffff;
    margin: 0 0 4px 0;
}
.security-text-box p {
    font-size: 13px;
    color: #c084fc;
    line-height: 1.4;
    margin: 0;
    opacity: 0.9;
}
.input-wrapper {
    position: relative;
    width: 100%;
}
.input-wrapper input {
    width: 100%;
    padding: 15px 45px 15px 20px !important;
    border-radius: 14px !important;
    border: 1.5px solid #cbd5e1 !important;
    font-size: 15px !important;
    outline: none !important;
    background: #f8fafc !important;
    transition: all 0.3s ease !important;
}
.input-wrapper input:focus {
    border-color: #7c3aed !important;
    background: white !important;
    box-shadow: 0 0 0 4px rgba(124, 58, 237, 0.12) !important;
}
.toggle-icon-btn {
    position: absolute;
    right: 18px;
    top: 50%;
    transform: translateY(-50%);
    cursor: pointer;
    color: #64748b;
    font-size: 16px;
    transition: color 0.2s;
    display: flex;
    align-items: center;
    justify-content: center;
}
.toggle-icon-btn:hover {
    color: #7c3aed;
}
.strength-bar-container {
    margin-top: 8px;
    display: flex;
    align-items: center;
    justify-content: space-between;
}
.strength-bar-bg {
    width: 70%;
    height: 6px;
    background-color: #e2e8f0;
    border-radius: 3px;
    overflow: hidden;
}
.strength-bar-fill {
    width: 0%;
    height: 100%;
    border-radius: 3px;
    transition: width 0.3s ease, background-color 0.3s ease;
}
.requirements-list {
    list-style: none;
    padding: 0;
    margin: 15px 0 0 0;
    display: flex;
    flex-direction: column;
    gap: 8px;
}
.requirements-list li {
    font-size: 13px;
    color: #64748b;
    display: flex;
    align-items: center;
    gap: 10px;
    transition: color 0.3s ease;
}
.requirements-list li i {
    font-size: 12px;
}
</style>
</head>

<body>
<jsp:include page="partials/navbar.jsp" />

<section class="login-section">
    <div class="login-container">
        <!-- LEFT SIDE (MODERN SECURITY HERO) -->
        <div class="login-banner reset-banner">
            <!-- Animated Background Glow Blobs -->
            <div class="bg-glow-blob blob-1" style="width: 200px; height: 200px; background: #7c3aed; top: -40px; left: -40px; position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.3;"></div>
            <div class="bg-glow-blob blob-2" style="width: 250px; height: 250px; background: #f72585; bottom: -60px; right: -40px; position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.25;"></div>

            <div class="banner-text" style="z-index: 2;">
                <h1 style="font-size: 42px; font-weight: 800; line-height: 1.2; background: linear-gradient(135deg, #ffffff 40%, #e2d9ff 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">Secure Your Account</h1>
                <p style="font-size: 15px; color: rgba(255,255,255,0.8); margin-top: 10px; line-height: 1.6;">Create a strong, unique password to safeguard your personal details, order history, and saved payments.</p>
            </div>

            <!-- Security feature list with icons -->
            <div class="security-feature-list">
                <div class="security-feature-item">
                    <div class="security-icon-box">
                        <i class="fa-solid fa-key"></i>
                    </div>
                    <div class="security-text-box">
                        <h3>Strong Character Mix</h3>
                        <p>Requires uppercase, lowercase, numbers, and symbols.</p>
                    </div>
                </div>
                <div class="security-feature-item">
                    <div class="security-icon-box">
                        <i class="fa-solid fa-shield-halved"></i>
                    </div>
                    <div class="security-text-box">
                        <h3>BCrypt Encryption</h3>
                        <p>Your password is cryptographically salted and hashed.</p>
                    </div>
                </div>
                <div class="security-feature-item">
                    <div class="security-icon-box">
                        <i class="fa-solid fa-arrow-rotate-left"></i>
                    </div>
                    <div class="security-text-box">
                        <h3>Active Revocation</h3>
                        <p>Invalidates old password reset tokens on submission.</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- RIGHT SIDE -->
        <div class="login-form-container" style="position: relative;">
            
            <%
            String errorMessage = (String) request.getAttribute("errorMessage");
            String successMessage = (String) request.getAttribute("successMessage");
            Boolean resetSuccess = (Boolean) request.getAttribute("resetSuccess");
            
            if (resetSuccess != null && resetSuccess) {
            %>
            <!-- SUCCESS COUNTDOWN VIEW -->
            <div style="text-align: center; padding: 30px 0;">
                <div style="width: 80px; height: 80px; background: #f0fdf4; color: #16a34a; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 25px auto; font-size: 35px; border: 4px solid #bbf7d0; box-shadow: 0 10px 20px rgba(22, 163, 74, 0.15);">
                    <i class="fa-solid fa-check"></i>
                </div>
                <h2 style="font-size: 26px; font-weight: 800; color: #0f172a; margin-bottom: 12px;"><%= com.hidrip.util.XSSUtils.escapeHtml(successMessage) %></h2>
                <p style="font-size: 15px; color: #475569; margin-bottom: 35px;">Your new password is now active. Please use it for subsequent login attempts.</p>
                <div style="font-size: 14px; color: #64748b; background: #f8fafc; padding: 16px 24px; border-radius: 14px; display: inline-flex; align-items: center; gap: 12px; border: 1px solid #e2e8f0; font-weight: 500;">
                    <i class="fa-solid fa-spinner fa-spin" style="color: #7c3aed;"></i>
                    Redirecting to login in <span id="countdown" style="font-weight: 700; color: #7c3aed;">5</span> seconds...
                </div>
            </div>

            <script>
                document.addEventListener("DOMContentLoaded", function() {
                    let count = 5;
                    const countdownElem = document.getElementById("countdown");
                    const interval = setInterval(function() {
                        count--;
                        if (countdownElem) countdownElem.textContent = count;
                        if (count <= 0) {
                            clearInterval(interval);
                            window.location.href = "${pageContext.request.contextPath}/login";
                        }
                    }, 1000);
                });
            </script>
            <%
            } else {
            %>
            
            <h2 style="font-size: 32px; font-weight: 800; color: #0f172a; margin-bottom: 25px;">Reset Password</h2>

            <!-- MESSAGES -->
            <% if (errorMessage != null) { %>
            <div class="error-message" style="background: #fef2f2; color: #dc2626; padding: 14px 20px; border-radius: 14px; font-size: 14px; margin-bottom: 25px; border: 1px solid #fecaca; display: flex; align-items: center; gap: 10px;">
                <i class="fa-solid fa-circle-exclamation"></i> <span><%= com.hidrip.util.XSSUtils.escapeHtml(errorMessage) %></span>
            </div>
            <% } %>

            <% if (request.getAttribute("token") != null) { %>
            <!-- RESET PASSWORD FORM -->
            <form action="${pageContext.request.contextPath}/reset-password" method="post" onsubmit="return validateForm()">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="token" value="<%= request.getAttribute("token") %>">

                <!-- NEW PASSWORD -->
                <div class="form-group" style="margin-bottom: 20px;">
                    <label style="display: block; margin-bottom: 8px; font-weight: 600; font-size: 14px; color: #334155;">New Password</label>
                    <div class="input-wrapper">
                        <input type="password" id="password" name="password" placeholder="Create a strong password" required>
                        <span class="toggle-icon-btn" onclick="togglePassVisibility('password', 'eyeIcon1')">
                            <i class="fa-solid fa-eye" id="eyeIcon1"></i>
                        </span>
                    </div>
                    
                    <!-- Password Strength Meter -->
                    <div class="strength-bar-container">
                        <div class="strength-bar-bg">
                            <div id="strength-bar" class="strength-bar-fill"></div>
                        </div>
                        <span id="strength-text">Strength: None</span>
                    </div>

                    <!-- Live Password Requirements -->
                    <ul class="requirements-list">
                        <li id="req-length"><i class="fa-regular fa-circle"></i> At least 8 characters</li>
                        <li id="req-upper"><i class="fa-regular fa-circle"></i> One uppercase letter (A-Z)</li>
                        <li id="req-lower"><i class="fa-regular fa-circle"></i> One lowercase letter (a-z)</li>
                        <li id="req-digit"><i class="fa-regular fa-circle"></i> One digit (0-9)</li>
                        <li id="req-special"><i class="fa-regular fa-circle"></i> One special character (e.g. @$!%*?&)</li>
                    </ul>
                </div>

                <!-- CONFIRM PASSWORD -->
                <div class="form-group" style="margin-bottom: 30px;">
                    <label style="display: block; margin-bottom: 8px; font-weight: 600; font-size: 14px; color: #334155;">Confirm Password</label>
                    <div class="input-wrapper">
                        <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Repeat new password" required>
                        <span class="toggle-icon-btn" onclick="togglePassVisibility('confirmPassword', 'eyeIcon2')">
                            <i class="fa-solid fa-eye" id="eyeIcon2"></i>
                        </span>
                    </div>
                </div>

                <!-- SUBMIT BUTTON -->
                <button type="submit" class="login-btn" style="width: 100%; padding: 16px; background: linear-gradient(135deg, #7c3aed, #4f46e5); color: white; border: none; border-radius: 14px; font-size: 16px; font-weight: 700; cursor: pointer; box-shadow: 0 10px 20px rgba(124,58,237,0.25); transition: all 0.3s ease;">
                    Reset Password
                </button>
            </form>
            <% } else { %>
            <div class="error-message" style="background: #fef2f2; color: #dc2626; padding: 14px 20px; border-radius: 14px; font-size: 14px; margin-bottom: 25px; border: 1px solid #fecaca; display: flex; align-items: center; gap: 10px;">
                <i class="fa-solid fa-circle-exclamation"></i> <span>No valid token was provided. Please request a new password reset link.</span>
            </div>
            <% } %>
            
            <%
            }
            %>
        </div>
    </div>
</section>

<jsp:include page="partials/footer.jsp" />

<script>
function togglePassVisibility(inputId, eyeIconId) {
    const input = document.getElementById(inputId);
    const icon = document.getElementById(eyeIconId);
    if (input.type === "password") {
        input.type = "text";
        icon.className = "fa-solid fa-eye-slash";
    } else {
        input.type = "password";
        icon.className = "fa-solid fa-eye";
    }
}

// Live Validation & Strength Meter
const passwordInput = document.getElementById("password");
if (passwordInput) {
    passwordInput.addEventListener("input", function() {
        const val = passwordInput.value;
        
        // Validation flags
        const hasLength = val.length >= 8;
        const hasUpper = /[A-Z]/.test(val);
        const hasLower = /[a-z]/.test(val);
        const hasDigit = /[0-9]/.test(val);
        const hasSpecial = /[^A-Za-z0-9]/.test(val);
        
        // Update Requirements Icons
        updateRequirement("req-length", hasLength);
        updateRequirement("req-upper", hasUpper);
        updateRequirement("req-lower", hasLower);
        updateRequirement("req-digit", hasDigit);
        updateRequirement("req-special", hasSpecial);
        
        // Score Strength
        let score = 0;
        if (hasLength) score++;
        if (hasUpper) score++;
        if (hasLower) score++;
        if (hasDigit) score++;
        if (hasSpecial) score++;
        
        const strengthBar = document.getElementById("strength-bar");
        const strengthText = document.getElementById("strength-text");
        
        if (val.length === 0) {
            strengthBar.style.width = "0%";
            strengthBar.style.backgroundColor = "#e2e8f0";
            strengthText.textContent = "Strength: None";
            strengthText.style.color = "#94a3b8";
        } else if (score <= 2) {
            strengthBar.style.width = "33%";
            strengthBar.style.backgroundColor = "#ef4444";
            strengthText.textContent = "Strength: Weak";
            strengthText.style.color = "#ef4444";
        } else if (score <= 4) {
            strengthBar.style.width = "66%";
            strengthBar.style.backgroundColor = "#f97316";
            strengthText.textContent = "Strength: Medium";
            strengthText.style.color = "#f97316";
        } else {
            strengthBar.style.width = "100%";
            strengthBar.style.backgroundColor = "#22c55e";
            strengthText.textContent = "Strength: Strong";
            strengthText.style.color = "#22c55e";
        }
    });
}

function updateRequirement(elementId, isValid) {
    const elem = document.getElementById(elementId);
    if (!elem) return;
    const icon = elem.querySelector("i");
    if (isValid) {
        icon.className = "fa-solid fa-circle-check";
        icon.style.color = "#16a34a";
        elem.style.color = "#16a34a";
    } else {
        icon.className = "fa-regular fa-circle";
        icon.style.color = "#94a3b8";
        elem.style.color = "#64748b";
    }
}

function validateForm() {
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    
    // Check main validation rules
    const hasLength = password.length >= 8;
    const hasUpper = /[A-Z]/.test(password);
    const hasLower = /[a-z]/.test(password);
    const hasDigit = /[0-9]/.test(password);
    
    if (!hasLength || !hasUpper || !hasLower || !hasDigit) {
        alert("Password does not meet strength requirements. It must contain at least 8 characters, an uppercase letter, a lowercase letter, and a number.");
        return false;
    }
    if (password !== confirmPassword) {
        alert("Passwords do not match.");
        return false;
    }
    return true;
}
</script>
</body>
</html>
