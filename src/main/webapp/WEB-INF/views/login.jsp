<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>HiDrip - Login</title>



<!-- GLOBAL CSS -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/style.css">



<!-- PAGE CSS -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/login.css">



<!-- FONT AWESOME -->

<link rel="stylesheet"
href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
<link rel="stylesheet"
href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

</head>



<body>


<!-- ========================= -->
<!-- NAVBAR -->
<!-- ========================= -->

<jsp:include page="partials/navbar.jsp" />



<!-- ========================= -->
<!-- LOGIN SECTION -->
<!-- ========================= -->

<section class="login-section">


    <div class="login-container">


        <!-- LEFT SIDE -->

        <div class="login-banner">
            <!-- Animated Background Glow Blobs -->
            <div class="bg-glow-blob blob-1"></div>
            <div class="bg-glow-blob blob-2"></div>
            <div class="bg-glow-blob blob-3"></div>
            
            <!-- Floating Translucent Circles -->
            <div class="translucent-circle circle-1"></div>
            <div class="translucent-circle circle-2"></div>
            <div class="translucent-circle circle-3"></div>

            <div class="banner-text">
                <h1>Welcome Back</h1>
                <p>Login to continue shopping premium fashion collections.</p>
            </div>

            <!-- Parallax 3D Showcase Container -->
            <div class="scene-3d-wrapper">
                <div class="scene-3d">
                    <!-- Central Glassmorphic Card -->
                    <div class="central-glass-card">
                        <div class="brand-monogram">
                            <svg viewBox="0 0 100 100" width="70" height="70">
                                <defs>
                                    <linearGradient id="brandGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                                        <stop offset="0%" stop-color="#FF5BDE"/>
                                        <stop offset="100%" stop-color="#6C4DF6"/>
                                    </linearGradient>
                                    <filter id="logoGlow">
                                        <feGaussianBlur stdDeviation="4" result="blur"/>
                                        <feComposite in="SourceGraphic" in2="blur" operator="over"/>
                                    </filter>
                                </defs>
                                <path d="M28 25 V75 M28 50 H52 M52 25 V75" stroke="url(#brandGrad)" stroke-width="8" stroke-linecap="round" fill="none" filter="url(#logoGlow)"/>
                                <path d="M52 25 H65 C78 25, 78 75, 65 75 H52" stroke="url(#brandGrad)" stroke-width="8" stroke-linecap="round" fill="none" filter="url(#logoGlow)"/>
                            </svg>
                        </div>
                        <div class="card-glow"></div>
                    </div>

                    <!-- Floating Item 1: Sneaker -->
                    <div class="floating-item item-sneaker" data-depth="0.16">
                        <div class="item-inner anim-float-1">
                            <svg viewBox="0 0 100 100" width="120" height="120">
                                <defs>
                                    <linearGradient id="sneakerGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                                        <stop offset="0%" stop-color="#FF7BE5"/>
                                        <stop offset="100%" stop-color="#8E7BFF"/>
                                    </linearGradient>
                                    <linearGradient id="soleGrad" x1="0%" y1="0%" x2="100%" y2="0%">
                                        <stop offset="0%" stop-color="#ffffff"/>
                                        <stop offset="100%" stop-color="#ddddff"/>
                                    </linearGradient>
                                </defs>
                                <path d="M15 65 L30 40 L55 35 L75 48 L85 62 L85 70 L15 70 Z" fill="url(#sneakerGrad)"/>
                                <path d="M12 70 C12 70, 40 73, 88 70 L88 75 C88 75, 40 77, 12 75 Z" fill="url(#soleGrad)"/>
                                <path d="M38 45 L50 38 M41 49 L53 42 M44 53 L56 46" stroke="#ffffff" stroke-width="2.5" stroke-linecap="round"/>
                                <path d="M55 35 L68 44 L72 56" fill="none" stroke="rgba(255,255,255,0.4)" stroke-width="2"/>
                                <circle cx="28" cy="55" r="4" fill="rgba(255,255,255,0.5)"/>
                            </svg>
                        </div>
                    </div>

                    <!-- Floating Item 2: Hoodie -->
                    <div class="floating-item item-hoodie" data-depth="0.08">
                        <div class="item-inner anim-float-2">
                            <svg viewBox="0 0 100 100" width="110" height="110">
                                <defs>
                                    <linearGradient id="hoodieGrad" x1="0%" y1="0%" x2="0%" y2="100%">
                                        <stop offset="0%" stop-color="#a259ff"/>
                                        <stop offset="100%" stop-color="#6200ea"/>
                                    </linearGradient>
                                </defs>
                                <path d="M50 15 C50 15, 52 10, 48 10 C45 10, 45 14, 48 16 L50 20" stroke="#cccccc" stroke-width="2" fill="none"/>
                                <path d="M30 35 L40 22 L50 25 L60 22 L70 35 L65 50 L63 80 L37 80 L35 50 Z" fill="url(#hoodieGrad)"/>
                                <path d="M30 35 L18 55 L24 58 L33 45" fill="url(#hoodieGrad)"/>
                                <path d="M70 35 L82 55 L76 58 L67 45" fill="url(#hoodieGrad)"/>
                                <path d="M40 22 C40 22, 50 16, 60 22 C60 22, 50 30, 40 22 Z" fill="#3a0ca3"/>
                                <path d="M46 30 L44 42 M54 30 L56 42" stroke="#ffffff" stroke-width="2" stroke-linecap="round"/>
                            </svg>
                        </div>
                    </div>

                    <!-- Floating Item 3: Shopping Bag -->
                    <div class="floating-item item-bag" data-depth="0.22">
                        <div class="item-inner anim-float-3">
                            <svg viewBox="0 0 100 100" width="95" height="95">
                                <defs>
                                    <linearGradient id="bagGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                                        <stop offset="0%" stop-color="#7209b7"/>
                                        <stop offset="100%" stop-color="#f72585"/>
                                    </linearGradient>
                                </defs>
                                <path d="M25 35 L75 35 L80 85 L20 85 Z" fill="url(#bagGrad)"/>
                                <path d="M25 35 L75 35 L73 45 L27 45 Z" fill="rgba(255,255,255,0.15)"/>
                                <path d="M40 35 C40 35, 40 20, 50 20 C60 20, 60 35, 60 35" stroke="#ffffff" stroke-width="3" stroke-linecap="round" fill="none"/>
                                <text x="50" y="65" font-family="'Poppins', sans-serif" font-size="8" font-weight="700" fill="#ffe259" text-anchor="middle" letter-spacing="1">HiDrip</text>
                            </svg>
                        </div>
                    </div>

                    <!-- Floating Item 4: Wrist Watch -->
                    <div class="floating-item item-watch" data-depth="0.12">
                        <div class="item-inner anim-float-4">
                            <svg viewBox="0 0 100 100" width="80" height="80">
                                <defs>
                                    <linearGradient id="goldGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                                        <stop offset="0%" stop-color="#ffe259"/>
                                        <stop offset="100%" stop-color="#ffa751"/>
                                    </linearGradient>
                                    <radialGradient id="dialGrad" cx="50%" cy="50%" r="50%">
                                        <stop offset="0%" stop-color="#2d124d"/>
                                        <stop offset="100%" stop-color="#0c0314"/>
                                    </radialGradient>
                                </defs>
                                <path d="M40 10 H60 V90 H40 Z" fill="#1e1b29" rx="4"/>
                                <path d="M44 10 H56 V90 H44 Z" fill="url(#goldGrad)" opacity="0.3"/>
                                <circle cx="50" cy="50" r="30" fill="url(#goldGrad)"/>
                                <circle cx="50" cy="50" r="26" fill="url(#dialGrad)"/>
                                <line x1="50" y1="28" x2="50" y2="32" stroke="url(#goldGrad)" stroke-width="2"/>
                                <line x1="50" y1="72" x2="50" y2="68" stroke="url(#goldGrad)" stroke-width="2"/>
                                <line x1="28" y1="50" x2="32" y2="50" stroke="url(#goldGrad)" stroke-width="2"/>
                                <line x1="72" y1="50" x2="68" y2="50" stroke="url(#goldGrad)" stroke-width="2"/>
                                <line x1="50" y1="50" x2="50" y2="38" stroke="#ffffff" stroke-width="2" stroke-linecap="round"/>
                                <line x1="50" y1="50" x2="62" y2="50" stroke="#ff33cc" stroke-width="1.5" stroke-linecap="round"/>
                                <circle cx="50" cy="50" r="3" fill="#ffffff"/>
                            </svg>
                        </div>
                    </div>

                    <!-- Floating Item 5: Sunglasses -->
                    <div class="floating-item item-sunglasses" data-depth="0.18">
                        <div class="item-inner anim-float-5">
                            <svg viewBox="0 0 100 100" width="90" height="90">
                                <defs>
                                    <linearGradient id="lensGrad" x1="0%" y1="0%" x2="0%" y2="100%">
                                        <stop offset="0%" stop-color="#ff007f" stop-opacity="0.85"/>
                                        <stop offset="100%" stop-color="#7f00ff" stop-opacity="0.6"/>
                                    </linearGradient>
                                </defs>
                                <path d="M15 45 C20 40, 45 40, 48 45 C48 45, 50 48, 52 45 C55 40, 80 40, 85 45 C88 48, 83 62, 70 62 C57 62, 53 52, 48 52 C43 52, 39 62, 26 62 C13 62, 8 48, 15 45 Z" fill="#120c1f" stroke="rgba(255,255,255,0.2)" stroke-width="1"/>
                                <path d="M47 44 C47 44, 50 42, 53 44" stroke="#ffd700" stroke-width="2.5" fill="none"/>
                                <path d="M15 45 L8 42 M85 45 L92 42" stroke="#ffd700" stroke-width="2.5" stroke-linecap="round"/>
                                <path d="M18 47 C22 43, 42 43, 45 47 C45 47, 42 58, 29 58 C18 58, 15 50, 18 47 Z" fill="url(#lensGrad)"/>
                                <path d="M82 47 C78 43, 58 43, 55 47 C55 47, 58 58, 71 58 C82 58, 85 50, 82 47 Z" fill="url(#lensGrad)"/>
                                <path d="M22 46 L32 56 M72 46 L62 56" stroke="rgba(255,255,255,0.3)" stroke-width="2" stroke-linecap="round"/>
                            </svg>
                        </div>
                    </div>

                </div>
            </div>
        </div>



        <!-- RIGHT SIDE -->

        <div class="login-form-container">


            <h2>

                Login Account

            </h2>



            <!-- ERROR MESSAGE -->

            <%
            String errorMessage =
            (String) request.getAttribute(
                    "errorMessage");

            if(errorMessage != null){
            %>

            <div class="error-message">

                <%= com.hidrip.util.XSSUtils.escapeHtml(errorMessage) %>

            </div>

            <%
            }
            %>



            <!-- LOGIN FORM -->

            <form action="${pageContext.request.contextPath}/login"
                  method="post">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">


                <!-- EMAIL -->

                <div class="form-group">

                    <label>

                        Email Address

                    </label>

                    <input type="email"
                           name="email"
                           value="<%= request.getAttribute("email") != null ? com.hidrip.util.XSSUtils.escapeHtml((String)request.getAttribute("email")) : "" %>"
                           placeholder="Enter email"
                           required>

                </div>



                <!-- PASSWORD -->

                <div class="form-group">

                    <label>

                        Password

                    </label>

                   <div class="password-wrapper">

    <input type="password"
           id="password"
           name="password"
           placeholder="Enter Password"
           required>





    <span class="toggle-password"
          onclick="togglePassword()">

        <i class="fa-solid fa-eye"
           id="eyeIcon"></i>

    </span>

</div>
                    <div style="text-align: right; margin-top: 8px;">
                        <a href="${pageContext.request.contextPath}/forgot-password" style="color: #7c3aed; font-size: 14px; text-decoration: none; font-weight: 500; transition: color 0.2s;" onmouseover="this.style.color='#6d28d9'" onmouseout="this.style.color='#7c3aed'">Forgot Password?</a>
                    </div>
                </div>



                <!-- LOGIN BUTTON -->

                <button type="submit"
                        class="login-btn">

                    Login

                </button>



                <!-- REGISTER LINK -->

                <p class="register-link">

                    Don't have an account?

                    <a href="${pageContext.request.contextPath}/register">

                        Create Account

                    </a>

                </p>

            </form>

        </div>

    </div>

</section>



<!-- ========================= -->
<!-- FOOTER -->
<!-- ========================= -->

<jsp:include page="partials/footer.jsp" />


<script>

function togglePassword(){

    const passwordInput =
    document.getElementById(
    "password");



    const eyeIcon =
    document.getElementById(
    "eyeIcon");





    if(passwordInput.type === "password"){

        passwordInput.type = "text";



        eyeIcon.classList.remove(
        "fa-eye");



        eyeIcon.classList.add(
        "fa-eye-slash");
    }

    else{

        passwordInput.type =
        "password";



        eyeIcon.classList.remove(
        "fa-eye-slash");



        eyeIcon.classList.add(
        "fa-eye");
    }
}

// 3D Parallax Mouse Interaction (Phase 6.4)
document.addEventListener("DOMContentLoaded", function() {
    const banner = document.querySelector(".login-banner");
    const items = document.querySelectorAll(".floating-item");
    
    // Check user preference for reduced motion
    const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
    
    if (banner && items.length > 0 && !prefersReducedMotion.matches) {
        banner.addEventListener("mousemove", function(e) {
            const rect = banner.getBoundingClientRect();
            const x = e.clientX - rect.left - (rect.width / 2);
            const y = e.clientY - rect.top - (rect.height / 2);
            
            items.forEach(item => {
                const depth = parseFloat(item.getAttribute("data-depth")) || 0.1;
                const moveX = x * depth;
                const moveY = y * depth;
                
                // Set custom translation variables for CSS/transform
                item.style.transform = `translate3d(${moveX}px, ${moveY}px, 0)`;
            });
        });
        
        banner.addEventListener("mouseleave", function() {
            items.forEach(item => {
                item.style.transform = "translate3d(0, 0, 0)";
                item.style.transition = "transform 0.5s cubic-bezier(0.25, 0.46, 0.45, 0.94)";
            });
        });
        
        banner.addEventListener("mouseenter", function() {
            items.forEach(item => {
                item.style.transition = "none";
            });
        });
    }
});

</script>
</body>
</html>