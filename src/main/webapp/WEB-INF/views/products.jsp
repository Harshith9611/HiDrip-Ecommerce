<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="com.hidrip.model.Product"%>
<%@ page import="com.hidrip.util.XSSUtils"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>HiDrip | Premium Fashion Catalog</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/products.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css" />
</head>
<body>

    <!-- SHARED NAVBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- HERO HEADER -->
    <section class="products-hero">
        <div class="hero-decorative-blobs">
            <div class="blob blob-1"></div>
            <div class="blob blob-2"></div>
        </div>
        <div class="hero-content">
            <h1 class="hero-title">Wear Confidence,<br> Wear HiDrip.</h1>
            <p class="hero-subtitle">Discover premium fashion collections curated for modern lifestyles.</p>
        </div>
    </section>

    <!-- FULL-WIDTH CATALOG CONTAINER -->
    <main class="products-page">
        <div class="products-container">
            <form action="${pageContext.request.contextPath}/products" method="get" id="discoveryForm">
                <!-- Hidden inputs to retain state -->
                <input type="hidden" name="page" id="pageField" value="<%= request.getAttribute("currentPage") %>">

                <div class="catalog-controls">
                    <div class="search-box-catalog">
                        <input type="text" name="keyword" id="keywordField" placeholder="Search products..." value="<%= request.getAttribute("keyword") != null ? XSSUtils.escapeHtml((String)request.getAttribute("keyword")) : "" %>">
                        <button type="submit" class="btn-search-catalog">
                            Search
                        </button>
                    </div>
                    
                    <div class="sort-box-catalog">
                        <% String currentSort = (String) request.getAttribute("currentSort"); %>
                        <select name="sortBy" id="sortBySelect" onchange="submitDiscoveryForm()">
                            <option value="newest" <%= "newest".equals(currentSort) ? "selected" : "" %>>Newest Arrivals</option>
                            <option value="bestSelling" <%= "bestSelling".equals(currentSort) ? "selected" : "" %>>Best Selling</option>
                            <option value="rating" <%= "rating".equals(currentSort) ? "selected" : "" %>>Highest Rated</option>
                            <option value="priceAsc" <%= "priceAsc".equals(currentSort) ? "selected" : "" %>>Price: Low to High</option>
                            <option value="priceDesc" <%= "priceDesc".equals(currentSort) ? "selected" : "" %>>Price: High to Low</option>
                            <option value="discount" <%= "discount".equals(currentSort) ? "selected" : "" %>>Biggest Discount</option>
                            <option value="nameAsc" <%= "nameAsc".equals(currentSort) ? "selected" : "" %>>Name: A-Z</option>
                            <option value="nameDesc" <%= "nameDesc".equals(currentSort) ? "selected" : "" %>>Name: Z-A</option>
                        </select>
                    </div>
                </div>

                <div class="catalog-subheader">
                    <span class="products-count-label">
                        <strong><%= request.getAttribute("totalProducts") %></strong> Products Found
                    </span>
                </div>

                <!-- Product Cards Grid -->
                <div class="products-grid">
                    <%
                    List<Product> productsList = (List<Product>) request.getAttribute("products");
                    if (productsList != null && !productsList.isEmpty()) {
                        for (Product p : productsList) {
                            double origP = p.getPrice();
                            double discP = p.getSellingPrice();
                    %>
                            <div class="product-card" onclick="location.href='${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>';">
                                <div class="product-img-box">
                                    <img src="${pageContext.request.contextPath}/<%= XSSUtils.escapeHtml(p.getImageUrl()) %>" alt="<%= XSSUtils.escapeHtml(p.getProductName()) %>">
                                    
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
                                    <span class="product-brand-tag"><%= XSSUtils.escapeHtml(p.getBrand()) %></span>
                                    <h3 class="product-title-tag"><%= XSSUtils.escapeHtml(p.getProductName()) %></h3>
                                    <p class="product-desc-tag"><%= XSSUtils.escapeHtml(p.getDescription()) %></p>
                                    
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
                    <%
                        }
                    } else {
                    %>
                        <!-- PREMIUM EMPTY STATE SYSTEM -->
                        <div class="catalog-empty-state">
                            <div class="empty-icon-circle">
                                <i class="fa-solid fa-magnifying-glass-minus"></i>
                            </div>
                            <h2>No Products Found</h2>
                            <p>We couldn't find any products matching your search term.</p>
                            <div class="empty-state-buttons">
                                <a href="${pageContext.request.contextPath}/products" class="btn-empty-browse">Browse All Products</a>
                            </div>
                        </div>
                    <% } %>
                </div>

                <!-- SERVER-SIDE PAGINATION BAR -->
                <%
                int currentPage = (Integer) request.getAttribute("currentPage");
                int totalPages = (Integer) request.getAttribute("totalPages");
                if (totalPages > 1) {
                %>
                    <div class="pagination-bar">
                        <!-- Prev control -->
                        <% if (currentPage > 1) { %>
                            <button type="button" class="page-arrow" onclick="changePage(<%= currentPage - 1 %>)">
                                <i class="fa-solid fa-angle-left"></i> Previous
                            </button>
                        <% } else { %>
                            <button type="button" class="page-arrow disabled" disabled>
                                <i class="fa-solid fa-angle-left"></i> Previous
                            </button>
                        <% } %>

                        <!-- Numbered pages -->
                        <div class="page-numbers">
                            <%
                            for (int i = 1; i <= totalPages; i++) {
                                if (i == currentPage) {
                            %>
                                    <span class="page-num active"><%= i %></span>
                            <% } else { %>
                                    <button type="button" class="page-num" onclick="changePage(<%= i %>)"><%= i %></button>
                            <%
                                }
                            }
                            %>
                        </div>

                        <!-- Next control -->
                        <% if (currentPage < totalPages) { %>
                            <button type="button" class="page-arrow" onclick="changePage(<%= currentPage + 1 %>)">
                                Next <i class="fa-solid fa-angle-right"></i>
                            </button>
                        <% } else { %>
                            <button type="button" class="page-arrow disabled" disabled>
                                Next <i class="fa-solid fa-angle-right"></i>
                            </button>
                        <% } %>
                    </div>
                <% } %>
            </form>
        </div>
    </main>

    <!-- FOOTER -->
    <jsp:include page="partials/footer.jsp" />

    <!-- JS ACTIONS -->
    <script src="${pageContext.request.contextPath}/assets/js/products.js"></script>

</body>
</html>
