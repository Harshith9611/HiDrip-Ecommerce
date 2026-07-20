<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.Product" %>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>HiDrip - Home</title>



<!-- GLOBAL CSS -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/style.css">



<!-- HOME CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/home.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/products.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/recommendations.css">

<!-- FONT AWESOME -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>



<body>


<!-- ========================= -->
<!-- SHARED NAVBAR -->
<!-- ========================= -->

<jsp:include page="partials/navbar.jsp" />



<!-- ========================= -->
<!-- HERO SECTION -->
<!-- ========================= -->

<section class="home-hero">

    <div class="hero-content">

        <h1>

            Discover Modern Fashion

        </h1>

        <p>

            Explore premium fashion collections
            for Men, Women, Kids and Accessories.

        </p>

        <div class="hero-buttons">

            <a href="${pageContext.request.contextPath}/products"
               class="primary-btn">

                Shop Now

            </a>

            <a href="#featured-products"
               class="secondary-btn">

                Explore

            </a>

        </div>

    </div>

</section>






<!-- ========================================= -->
<!-- RECOMMENDATION SECTIONS -->
<!-- ========================================= -->

<!-- 1. TRENDING PRODUCTS -->
<%
List<Product> trendingList = (List<Product>) request.getAttribute("trendingProducts");
if (trendingList != null && !trendingList.isEmpty()) {
%>
<section class="recommendations-section">
    <div class="container">
        <h2 class="section-title-rec">Trending Now</h2>
        <div class="carousel-wrapper">
            <button type="button" class="carousel-btn carousel-btn-prev"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="carousel-container">
                <div class="carousel-track">
                    <%
                    for (Product p : trendingList) {
                        double origP = p.getPrice();
                        double discP = p.getSellingPrice();
                    %>
                        <div class="carousel-item">
                            <div class="product-card" onclick="location.href='${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>';">
                                <div class="product-img-box">
                                    <img src="${pageContext.request.contextPath}/<%= com.hidrip.util.XSSUtils.escapeHtml(p.getImageUrl()) %>" alt="<%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %>">
                                    
                                    <!-- Wishlist Form overlay -->
                                    <form action="${pageContext.request.contextPath}/wishlist" method="post" onclick="event.stopPropagation();" class="wishlist-form-overlay">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="wishlist-circle-btn">
                                            <i class="fa-regular fa-heart"></i>
                                        </button>
                                    </form>
                                </div>
                                <div class="product-details-box">
                                    <span class="product-brand-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getBrand()) %></span>
                                    <h3 class="product-title-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %></h3>
                                    <p class="product-desc-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getDescription()) %></p>
                                    
                                    <div class="product-rating-box">
                                        <span class="rating-stars">★★★★★</span>
                                        <span class="rating-number">4.5</span>
                                    </div>

                                    <div class="product-price-box">
                                        <% if (p.getDiscountPercent() > 0) { %>
                                            <span class="sale-price">₹<%= (int)discP %></span>
                                            <span class="original-price">₹<%= (int)origP %></span>
                                            <span class="discount-badge"><%= (int)p.getDiscountPercent() %>% OFF</span>
                                        <% } else { %>
                                            <span class="sale-price">₹<%= (int)origP %></span>
                                        <% } %>
                                    </div>

                                    <form action="${pageContext.request.contextPath}/add-to-cart" method="post" onclick="event.stopPropagation();" style="margin-top: 15px;">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="btn-add-cart">Add To Cart</button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    <% } %>
                </div>
            </div>
            <button type="button" class="carousel-btn carousel-btn-next"><i class="fa-solid fa-chevron-right"></i></button>
        </div>
    </div>
</section>
<% } %>

<!-- 2. NEW ARRIVALS -->
<%
List<Product> arrivalsList = (List<Product>) request.getAttribute("newArrivals");
if (arrivalsList != null && !arrivalsList.isEmpty()) {
%>
<section class="recommendations-section">
    <div class="container">
        <h2 class="section-title-rec">New Arrivals</h2>
        <div class="carousel-wrapper">
            <button type="button" class="carousel-btn carousel-btn-prev"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="carousel-container">
                <div class="carousel-track">
                    <%
                    for (Product p : arrivalsList) {
                        double origP = p.getPrice();
                        double discP = p.getSellingPrice();
                    %>
                        <div class="carousel-item">
                            <div class="product-card" onclick="location.href='${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>';">
                                <div class="product-img-box">
                                    <img src="${pageContext.request.contextPath}/<%= com.hidrip.util.XSSUtils.escapeHtml(p.getImageUrl()) %>" alt="<%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %>">
                                    
                                    <!-- Wishlist Form overlay -->
                                    <form action="${pageContext.request.contextPath}/wishlist" method="post" onclick="event.stopPropagation();" class="wishlist-form-overlay">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="wishlist-circle-btn">
                                            <i class="fa-regular fa-heart"></i>
                                        </button>
                                    </form>
                                </div>
                                <div class="product-details-box">
                                    <span class="product-brand-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getBrand()) %></span>
                                    <h3 class="product-title-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %></h3>
                                    <p class="product-desc-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getDescription()) %></p>
                                    
                                    <div class="product-rating-box">
                                        <span class="rating-stars">★★★★★</span>
                                        <span class="rating-number">4.5</span>
                                    </div>

                                    <div class="product-price-box">
                                        <% if (p.getDiscountPercent() > 0) { %>
                                            <span class="sale-price">₹<%= (int)discP %></span>
                                            <span class="original-price">₹<%= (int)origP %></span>
                                            <span class="discount-badge"><%= (int)p.getDiscountPercent() %>% OFF</span>
                                        <% } else { %>
                                            <span class="sale-price">₹<%= (int)origP %></span>
                                        <% } %>
                                    </div>

                                    <form action="${pageContext.request.contextPath}/add-to-cart" method="post" onclick="event.stopPropagation();" style="margin-top: 15px;">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="btn-add-cart">Add To Cart</button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    <% } %>
                </div>
            </div>
            <button type="button" class="carousel-btn carousel-btn-next"><i class="fa-solid fa-chevron-right"></i></button>
        </div>
    </div>
</section>
<% } %>

<!-- 3. RECENTLY VIEWED PRODUCTS -->
<%
List<Product> homeRecentlyViewed = (List<Product>) request.getAttribute("recentlyViewedProducts");
if (homeRecentlyViewed != null && !homeRecentlyViewed.isEmpty()) {
%>
<section class="recommendations-section">
    <div class="container">
        <h2 class="section-title-rec">Recently Viewed</h2>
        <div class="carousel-wrapper">
            <button type="button" class="carousel-btn carousel-btn-prev"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="carousel-container">
                <div class="carousel-track">
                    <%
                    for (Product p : homeRecentlyViewed) {
                        double origP = p.getPrice();
                        double discP = p.getSellingPrice();
                    %>
                        <div class="carousel-item">
                            <div class="product-card" onclick="location.href='${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>';">
                                <div class="product-img-box">
                                    <img src="${pageContext.request.contextPath}/<%= com.hidrip.util.XSSUtils.escapeHtml(p.getImageUrl()) %>" alt="<%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %>">
                                    
                                    <!-- Wishlist Form overlay -->
                                    <form action="${pageContext.request.contextPath}/wishlist" method="post" onclick="event.stopPropagation();" class="wishlist-form-overlay">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="wishlist-circle-btn">
                                            <i class="fa-regular fa-heart"></i>
                                        </button>
                                    </form>
                                </div>
                                <div class="product-details-box">
                                    <span class="product-brand-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getBrand()) %></span>
                                    <h3 class="product-title-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %></h3>
                                    <p class="product-desc-tag"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getDescription()) %></p>
                                    
                                    <div class="product-rating-box">
                                        <span class="rating-stars">★★★★★</span>
                                        <span class="rating-number">4.5</span>
                                    </div>

                                    <div class="product-price-box">
                                        <% if (p.getDiscountPercent() > 0) { %>
                                            <span class="sale-price">₹<%= (int)discP %></span>
                                            <span class="original-price">₹<%= (int)origP %></span>
                                            <span class="discount-badge"><%= (int)p.getDiscountPercent() %>% OFF</span>
                                        <% } else { %>
                                            <span class="sale-price">₹<%= (int)origP %></span>
                                        <% } %>
                                    </div>

                                    <form action="${pageContext.request.contextPath}/add-to-cart" method="post" onclick="event.stopPropagation();" style="margin-top: 15px;">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="btn-add-cart">Add To Cart</button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    <% } %>
                </div>
            </div>
            <button type="button" class="carousel-btn carousel-btn-next"><i class="fa-solid fa-chevron-right"></i></button>
        </div>
    </div>
</section>
<% } %>

<script src="${pageContext.request.contextPath}/assets/js/recommendations.js"></script>

<!-- ========================= -->
<!-- SHARED FOOTER -->
<!-- ========================= -->
<jsp:include page="partials/footer.jsp" />



</body>
</html>