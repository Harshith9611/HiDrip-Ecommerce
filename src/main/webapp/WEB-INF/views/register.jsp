<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>HiDrip - Register</title>

<!-- GLOBAL CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
<!-- PAGE CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/register.css">
<!-- FONT AWESOME -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>

<body>
<jsp:include page="partials/navbar.jsp" />

<section class="register-section">
    <div class="register-container">
        <!-- LEFT SIDE (PREMIUM FASHION HERO) -->
        <div class="register-banner">
            <div class="banner-text">
                <h1>Create Your Style</h1>
                <p>Join thousands of fashion enthusiasts discovering premium collections every day.</p>
            </div>

            <!-- Features list with staggered fade-in classes -->
            <ul class="feature-checklist">
                <li class="feature-check-item stagger-1">
                    <i class="fa-solid fa-check"></i> Exclusive Collections
                </li>
                <li class="feature-check-item stagger-2">
                    <i class="fa-solid fa-credit-card"></i> Fast & Secure Checkout
                </li>
                <li class="feature-check-item stagger-3">
                    <i class="fa-solid fa-truck-fast"></i> Order Tracking
                </li>
                <li class="feature-check-item stagger-4">
                    <i class="fa-solid fa-gem"></i> Premium Experience
                </li>
            </ul>

            <!-- Floating 3D Showcase -->
            <div class="banner-showcase">
                <div class="glass-show-card">
                    <!-- Glassmorphic Card Container -->
                    <div style="font-size: 24px; font-weight: 800; opacity: 0.15; letter-spacing: 2px;">HiDrip</div>
                    
                    <!-- Floating Bag SVG -->
                    <div class="floating-bag">
                        <svg viewBox="0 0 100 100" width="90" height="90">
                            <defs>
                                <linearGradient id="bagGradReg" x1="0%" y1="0%" x2="100%" y2="100%">
                                    <stop offset="0%" stop-color="#FF5BDE"/>
                                    <stop offset="100%" stop-color="#7209b7"/>
                                </linearGradient>
                            </defs>
                            <path d="M25 35 L75 35 L80 85 L20 85 Z" fill="url(#bagGradReg)"/>
                            <path d="M25 35 L75 35 L73 45 L27 45 Z" fill="rgba(255,255,255,0.15)"/>
                            <path d="M40 35 C40 35, 40 20, 50 20 C60 20, 60 35, 60 35" stroke="#ffffff" stroke-width="3.5" stroke-linecap="round" fill="none"/>
                        </svg>
                    </div>

                    <!-- Floating Sneaker SVG -->
                    <div class="floating-sneaker">
                        <svg viewBox="0 0 100 100" width="110" height="110">
                            <defs>
                                <linearGradient id="sneakerGradReg" x1="0%" y1="0%" x2="100%" y2="100%">
                                    <stop offset="0%" stop-color="#6C4DF6"/>
                                    <stop offset="100%" stop-color="#4ef6d2"/>
                                </linearGradient>
                                <linearGradient id="soleGradReg" x1="0%" y1="0%" x2="100%" y2="0%">
                                    <stop offset="0%" stop-color="#ffffff"/>
                                    <stop offset="100%" stop-color="#e0e0ff"/>
                                </linearGradient>
                            </defs>
                            <path d="M15 65 L30 40 L55 35 L75 48 L85 62 L85 70 L15 70 Z" fill="url(#sneakerGradReg)"/>
                            <path d="M12 70 C12 70, 40 73, 88 70 L88 75 C88 75, 40 77, 12 75 Z" fill="url(#soleGradReg)"/>
                            <path d="M38 45 L50 38 M41 49 L53 42 M44 53 L56 46" stroke="#ffffff" stroke-width="2.5" stroke-linecap="round"/>
                        </svg>
                    </div>
                </div>
            </div>
        </div>

        <!-- RIGHT SIDE -->
        <div class="register-form-container" style="position: relative;">
            <!-- SUCCESS COUNTDOWN VIEW (HIDDEN BY DEFAULT) -->
            <div id="success-view" style="display: none; text-align: center; padding: 40px 0;">
                <div style="width: 90px; height: 90px; background: #f0fdf4; color: #16a34a; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 25px auto; font-size: 40px; border: 4px solid #bbf7d0; box-shadow: 0 10px 25px rgba(22, 163, 74, 0.18);">
                    <i class="fa-solid fa-circle-check"></i>
                </div>
                <h2 style="font-size: 28px; font-weight: 800; color: #0f172a; margin-bottom: 12px;">Welcome to HiDrip!</h2>
                <p style="font-size: 15px; color: #475569; margin-bottom: 35px;">Account Created Successfully! Your style journey starts now.</p>
                <div style="display: flex; flex-direction: column; align-items: center; gap: 15px;">
                    <div style="font-size: 14.5px; color: #64748b; background: #f8fafc; padding: 16px 24px; border-radius: 14px; display: inline-flex; align-items: center; gap: 12px; border: 1px solid #e2e8f0; font-weight: 500;">
                        <i class="fa-solid fa-spinner fa-spin" style="color: #6C4DF6;"></i>
                        Redirecting to login in <span id="countdown" style="font-weight: 700; color: #6C4DF6;">3</span> seconds...
                    </div>
                    <a href="${pageContext.request.contextPath}/login" class="register-btn" style="width: auto; padding: 12px 30px; font-size: 14.5px;">Go to Login <i class="fa-solid fa-arrow-right"></i></a>
                </div>
            </div>

            <!-- REGISTRATION FORM CONTENT wrapper -->
            <div id="form-view">
                <h2>Create Account</h2>

                <!-- ERROR MESSAGE -->
                <div id="ajax-error" class="error-message" style="display: none;">
                    <i class="fa-solid fa-circle-exclamation"></i> <span id="error-text"></span>
                </div>
                
                <%
                String errorMessage = (String) request.getAttribute("errorMessage");
                if (errorMessage != null) {
                %>
                <div class="error-message">
                    <i class="fa-solid fa-circle-exclamation"></i> <%= com.hidrip.util.XSSUtils.escapeHtml(errorMessage) %>
                </div>
                <% } %>

                <!-- REGISTER FORM -->
                <form action="${pageContext.request.contextPath}/register" method="post" id="register-form">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

                    <!-- FULL NAME -->
                    <div class="form-group">
                        <label>Full Name</label>
                        <input type="text"
                               name="fullName"
                               value="<%= request.getAttribute("fullName") != null ? com.hidrip.util.XSSUtils.escapeHtml((String)request.getAttribute("fullName")) : "" %>"
                               placeholder="e.g. Harshith"
                               required>
                    </div>

                    <!-- EMAIL -->
                    <div class="form-group">
                        <label>Email Address</label>
                        <input type="email"
                               name="email"
                               value="<%= request.getAttribute("email") != null ? com.hidrip.util.XSSUtils.escapeHtml((String)request.getAttribute("email")) : "" %>"
                               placeholder="e.g. harshith@example.com"
                               required>
                    </div>

                    <!-- PHONE -->
                    <div class="form-group">
                        <label>Phone Number</label>
                        <input type="text"
                               name="phone"
                               value="<%= request.getAttribute("phone") != null ? com.hidrip.util.XSSUtils.escapeHtml((String)request.getAttribute("phone")) : "" %>"
                               placeholder="e.g. 9876543218"
                               required>
                    </div>

                    <!-- PASSWORD -->
                    <div class="form-group">
                        <label>Password</label>
                        <div class="input-wrapper">
                            <input type="password"
                                   id="password"
                                   name="password"
                                   placeholder="Create a strong password"
                                   required>
                            <span class="toggle-icon-btn" onclick="togglePassVisibility('password', 'eyeIcon')">
                                <i class="fa-solid fa-eye" id="eyeIcon"></i>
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
                            <li id="req-length"><i class="fa-regular fa-circle"></i> 8+ characters</li>
                            <li id="req-upper"><i class="fa-regular fa-circle"></i> Uppercase letter</li>
                            <li id="req-lower"><i class="fa-regular fa-circle"></i> Lowercase letter</li>
                            <li id="req-digit"><i class="fa-regular fa-circle"></i> Number</li>
                            <li id="req-special"><i class="fa-regular fa-circle"></i> Special character</li>
                        </ul>
                    </div>

                    <!-- GENDER -->
                    <div class="form-group">
                        <label>Gender</label>
                        <select name="gender" required>
                            <option value="">Select Gender</option>
                            <option value="Male" <%= "Male".equals(request.getAttribute("gender")) ? "selected" : "" %>>Male</option>
                            <option value="Female" <%= "Female".equals(request.getAttribute("gender")) ? "selected" : "" %>>Female</option>
                        </select>
                    </div>

                    <!-- ADDRESS -->
                    <div class="form-group">
                        <label>Address</label>
                        <textarea name="address"
                                  rows="3"
                                  placeholder="Enter your shipping address"
                                  required><%= request.getAttribute("address") != null ? com.hidrip.util.XSSUtils.escapeHtml((String)request.getAttribute("address")) : "" %></textarea>
                    </div>

                    <!-- SUBMIT -->
                    <button type="submit" class="register-btn" id="submit-btn">
                        Create Account <i class="fa-solid fa-arrow-right"></i>
                    </button>

                    <!-- LOGIN LINK -->
                    <p class="login-link">
                        Already have an account?
                        <a href="${pageContext.request.contextPath}/login">Login</a>
                    </p>
                </form>
            </div>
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

// Intercept form submission using AJAX for premium success experience
const form = document.getElementById("register-form");
if (form) {
    form.addEventListener("submit", function(e) {
        e.preventDefault();
        
        const password = passwordInput.value;
        const hasLength = password.length >= 8;
        const hasUpper = /[A-Z]/.test(password);
        const hasLower = /[a-z]/.test(password);
        const hasDigit = /[0-9]/.test(password);
        
        if (!hasLength || !hasUpper || !hasLower || !hasDigit) {
            alert("Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, and one digit.");
            return;
        }

        const submitBtn = document.getElementById("submit-btn");
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fa-solid fa-circle-notch fa-spin"></i> Creating Account...';
        
        const errorContainer = document.getElementById("ajax-error");
        errorContainer.style.display = "none";

        const formData = new FormData(form);
        fetch(form.action, {
            method: 'POST',
            body: new URLSearchParams(formData),
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        })
        .then(response => {
            // Check if redirected (which means registration was successful and servlet returned redirect to login)
            if (response.redirected || response.url.includes("/login")) {
                showSuccessState();
            } else {
                return response.text().then(html => {
                    const parser = new DOMParser();
                    const doc = parser.parseFromString(html, 'text/html');
                    const errorDiv = doc.querySelector('.error-message');
                    if (errorDiv) {
                        showErrorState(errorDiv.textContent.trim());
                    } else {
                        // Success fallback
                        showSuccessState();
                    }
                });
            }
        })
        .catch(err => {
            showErrorState("A connection issue occurred. Please check your internet connection.");
        });
    });
}

function showErrorState(message) {
    const submitBtn = document.getElementById("submit-btn");
    submitBtn.disabled = false;
    submitBtn.innerHTML = 'Create Account <i class="fa-solid fa-arrow-right"></i>';

    const errorContainer = document.getElementById("ajax-error");
    const errorText = document.getElementById("error-text");
    errorText.textContent = message;
    errorContainer.style.display = "flex";
    errorContainer.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

function showSuccessState() {
    // Hide form view, show success view
    document.getElementById("form-view").style.display = "none";
    document.getElementById("success-view").style.display = "block";
    
    // Smooth scroll to top of card
    document.getElementById("success-view").scrollIntoView({ behavior: 'smooth' });

    // 3 second redirection countdown
    let count = 3;
    const countdownElem = document.getElementById("countdown");
    const interval = setInterval(function() {
        count--;
        if (countdownElem) countdownElem.textContent = count;
        if (count <= 0) {
            clearInterval(interval);
            window.location.href = "${pageContext.request.contextPath}/login";
        }
    }, 1000);
}
</script>
</body>
</html>