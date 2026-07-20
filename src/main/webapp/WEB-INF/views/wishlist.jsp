<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ page import="com.hidrip.model.Product" %>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HiDrip - Wishlist</title>

    <!-- GLOBAL CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">

    <!-- PAGE CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/wishlist.css">

    <!-- FONT AWESOME -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
</head>

<body>

    <!-- NAVBAR -->
    <jsp:include page="partials/navbar.jsp" />

    <!-- WISHLIST SECTION -->
    <section class="wishlist-section">
        <div class="container">
            <%
            List<Product> wishlistProducts = (List<Product>) request.getAttribute("wishlistProducts");
            if(wishlistProducts == null){
                wishlistProducts = Collections.emptyList();
            }
            %>

            <!-- TITLE -->
            <h1 class="wishlist-title">My Wishlist</h1>

            <%
            if(wishlistProducts.isEmpty()){
            %>
                <!-- EMPTY WISHLIST STATE -->
                <div class="empty-wishlist">
                    <div class="empty-icon-wrapper">
                        <i class="fa-regular fa-heart"></i>
                    </div>
                    <h2>Your Wishlist is Empty</h2>
                    <p>Looks like you haven't added any favourite products yet.</p>
                    <a href="${pageContext.request.contextPath}/products" class="shop-btn">
                        Explore Products
                    </a>
                </div>
            <%
            } else {
            %>
                <!-- PRODUCTS GRID -->
                <div class="wishlist-grid">
                    <%
                    for(Product p : wishlistProducts){
                        double finalPrice = p.getSellingPrice();
                    %>
                        <!-- PRODUCT CARD -->
                        <div class="wishlist-card">
                            <!-- REMOVE BUTTON (FLOATING ACTION) -->
                            <form action="${pageContext.request.contextPath}/wishlist" method="post" class="remove-form">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                <button type="submit" class="remove-btn" aria-label="Remove <%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %> from wishlist">
                                    <i class="fa-solid fa-xmark"></i>
                                </button>
                            </form>

                            <!-- IMAGE WRAPPER -->
                            <a href="${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>" class="wishlist-link">
                                <div class="wishlist-image-wrapper">
                                    <img src="${pageContext.request.contextPath}/<%= com.hidrip.util.XSSUtils.escapeHtml(p.getImageUrl()) %>" class="wishlist-image" alt="<%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %>">
                                </div>
                            </a>

                            <!-- INFO SECTION -->
                            <div class="wishlist-info">
                                <span class="wishlist-brand"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getBrand()) %></span>
                                
                                <a href="${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>" class="wishlist-link">
                                    <h2 class="wishlist-product-title"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %></h2>
                                </a>

                                <!-- RATING -->
                                <div class="wishlist-rating">
                                    <i class="fa-solid fa-star"></i>
                                    <i class="fa-solid fa-star"></i>
                                    <i class="fa-solid fa-star"></i>
                                    <i class="fa-solid fa-star"></i>
                                    <i class="fa-solid fa-star"></i>
                                    <span>4.5</span>
                                </div>

                                <!-- PRICE SECTION -->
                                <div class="wishlist-price-section">
                                    <span class="wishlist-final-price">₹<%= (int)finalPrice %></span>
                                    <% if (p.getDiscountPercent() > 0) { %>
                                        <span class="wishlist-original-price">₹<%= (int)p.getPrice() %></span>
                                        <span class="wishlist-discount-badge"><%= (int)p.getDiscountPercent() %>% OFF</span>
                                    <% } %>
                                </div>

                                <p class="wishlist-desc"><%= com.hidrip.util.XSSUtils.escapeHtml(p.getDescription()) %></p>

                                <!-- ACTION BUTTONS -->
                                <div class="wishlist-actions">
                                    <a href="${pageContext.request.contextPath}/product-details?id=<%= p.getProductId() %>" class="btn-view-details" aria-label="View details of <%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %>">
                                        View Details
                                    </a>
                                    
                                    <form action="${pageContext.request.contextPath}/cart" method="post" class="add-to-cart-form">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="btn-add-to-cart" aria-label="Add <%= com.hidrip.util.XSSUtils.escapeHtml(p.getProductName()) %> to cart">
                                            Add To Cart
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    <%
                    }
                    %>
                </div>
            <%
            }
            %>
        </div>
    </section>

    <!-- FOOTER -->
    <jsp:include page="partials/footer.jsp" />

</body>
</html>