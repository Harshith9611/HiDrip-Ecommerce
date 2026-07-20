<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="com.hidrip.model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.hidrip.model.Product" %>
<%@ page import="com.hidrip.model.ProductSize" %>
<%@ page import="com.hidrip.model.Category" %>
<%@ page import="com.hidrip.model.ProductReview" %>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>Product Details</title>

<!-- GLOBAL CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">

<!-- PAGE CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/product-details.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/reviews.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/products.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/recommendations.css">

<!-- FONT AWESOME -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

</head>

<body>

<!-- ========================================= -->
<!-- NAVBAR -->
<!-- ========================================= -->
<jsp:include page="partials/navbar.jsp" />

<%
Product product = (Product) request.getAttribute("product");
Category category = (Category) request.getAttribute("category");
List<ProductSize> sizes = (List<ProductSize>) request.getAttribute("sizes");

double originalPrice = product.getPrice();
double finalPrice = product.getSellingPrice();

int totalStock = 0;
String activeSize = "";
String activeSku = "N/A";
int activeStock = 0;
if (sizes != null && !sizes.isEmpty()) {
    for (ProductSize s : sizes) {
        if (s.isAvailable() && s.getStockQuantity() > 0) {
            if (activeSize.isEmpty()) {
                activeSize = s.getSizeLabel();
                activeSku = s.getSkuCode() != null ? s.getSkuCode() : "N/A";
                activeStock = s.getStockQuantity();
            }
            totalStock += s.getStockQuantity();
        }
    }
    if (activeSize.isEmpty()) {
        activeSize = sizes.get(0).getSizeLabel();
        activeSku = sizes.get(0).getSkuCode() != null ? sizes.get(0).getSkuCode() : "N/A";
        activeStock = sizes.get(0).getStockQuantity();
    }
}
%>

<!-- ========================================= -->
<!-- BREADCRUMB -->
<!-- ========================================= -->
<div class="breadcrumb-container container">
    <div class="breadcrumb-nav">
        <a href="${pageContext.request.contextPath}/">Home</a>
        <i class="fa-solid fa-chevron-right"></i>
        <a href="${pageContext.request.contextPath}/products">Products</a>
        <% if (category != null) { %>
            <i class="fa-solid fa-chevron-right"></i>
            <a href="${pageContext.request.contextPath}/products?categoryId=<%= category.getCategoryId() %>">
                <%= com.hidrip.util.XSSUtils.escapeHtml(category.getCategoryName()) %>
            </a>
        <% } %>
        <i class="fa-solid fa-chevron-right"></i>
        <span class="active-crumb"><%= com.hidrip.util.XSSUtils.escapeHtml(product.getProductName()) %></span>
    </div>
</div>

<!-- ========================================= -->
<!-- PRODUCT DETAILS -->
<!-- ========================================= -->
<section class="product-details-section">

<div class="container details-container">

    <!-- ========================================= -->
    <!-- LEFT : PRODUCT IMAGES -->
    <!-- ========================================= -->
    <div class="product-gallery">

        <!-- MAIN IMAGE -->
        <div class="main-image">
            <img id="mainProductImg" src="${pageContext.request.contextPath}/<%= product.getImageUrl() %>"
                 alt="<%= product.getProductName() %>">
        </div>

        <!-- THUMBNAILS -->
        <div class="thumbnail-images">
            <img src="${pageContext.request.contextPath}/<%= product.getImageUrl() %>" class="active-thumb" onclick="changeImage(this)">
            <img src="${pageContext.request.contextPath}/<%= product.getImageUrl() %>" onclick="changeImage(this)">
            <img src="${pageContext.request.contextPath}/<%= product.getImageUrl() %>" onclick="changeImage(this)">
        </div>

    </div>

    <!-- ========================================= -->
    <!-- RIGHT : PRODUCT INFO -->
    <!-- ========================================= -->
    <div class="product-info-section">

        <!-- BRAND -->
        <p class="product-brand">
            <%= com.hidrip.util.XSSUtils.escapeHtml(product.getBrand()) %>
        </p>

        <!-- PRODUCT TITLE -->
        <h1 class="product-name-title">
            <%= com.hidrip.util.XSSUtils.escapeHtml(product.getProductName()) %>
        </h1>

        <!-- STOCK STATUS -->
        <div class="stock-status-wrapper">
            <% if (sizes != null && !sizes.isEmpty() && totalStock <= 0) { %>
                <span class="stock-badge out-of-stock">
                    <i class="fa-solid fa-circle-xmark"></i> Out of Stock
                </span>
            <% } else { %>
                <span class="stock-badge in-stock">
                    <i class="fa-solid fa-circle-check"></i> In Stock
                </span>
            <% } %>
        </div>

        <!-- RATING -->
        <div class="rating">
            <i class="fa-solid fa-star"></i>
            <i class="fa-solid fa-star"></i>
            <i class="fa-solid fa-star"></i>
            <i class="fa-solid fa-star"></i>
            <i class="fa-regular fa-star"></i>
            <span>4.0 Ratings</span>
        </div>

        <!-- DESCRIPTION -->
        <p class="product-description">
            <%= com.hidrip.util.XSSUtils.escapeHtml(product.getDescription()) %>
        </p>

        <!-- PRICE SECTION -->
        <div class="price-section">
            <span class="final-price">
                ₹<%= (int)finalPrice %>
            </span>
            <span class="original-price">
                ₹<%= (int)originalPrice %>
            </span>
            <span class="discount-percent">
                <%= (int)product.getDiscountPercent() %>% OFF
            </span>
        </div>

        <!-- SIZE SECTION -->
        <div class="size-section">
            <h3>Select Size</h3>
            <div class="sizes" id="size-options">
                <%
                if (sizes != null && !sizes.isEmpty()) {
                    boolean firstActive = false;
                    for (int i = 0; i < sizes.size(); i++) {
                        ProductSize s = sizes.get(i);
                        if (!s.isAvailable()) {
                            continue; // Skip rendering hidden sizes entirely
                        }
                        boolean hasStock = s.getStockQuantity() > 0;
                        String activeClass = "";
                        if (hasStock && !firstActive) {
                            activeClass = "active";
                            firstActive = true;
                        }
                        String extraClass = hasStock ? "" : "out-of-stock-chip";
                %>
                    <button type="button" class="size-btn <%= activeClass %> <%= extraClass %>" data-size="<%= s.getSizeLabel() %>" data-sku="<%= s.getSkuCode() != null ? s.getSkuCode() : "N/A" %>" data-stock="<%= s.getStockQuantity() %>" data-available="true">
                        <%= s.getSizeLabel() %>
                    </button>
                <%
                    }
                } else {
                %>
                    <p style="color: #ef4444; font-weight: 600;">No sizes available (Missing product_sizes records in database).</p>
                <% } %>
            </div>
        </div>

        <!-- PRODUCT METADATA INFO SPECS -->
        <div class="product-meta-specs" style="background: #f8fafc; border-radius: 12px; padding: 20px; border: 1px solid #e2e8f0; margin-bottom: 30px; font-size: 13.5px; color: #475569;">
            <div style="margin-bottom: 8px; display: flex; justify-content: space-between;">
                <span>Category:</span>
                <strong style="color: #0f172a;"><%= category != null ? category.getCategoryName() : "N/A" %></strong>
            </div>
            <div style="margin-bottom: 8px; display: flex; justify-content: space-between;">
                <span>SKU Code:</span>
                <strong style="color: #0f172a;" id="product-sku"><%= activeSku %></strong>
            </div>
            <div style="margin-bottom: 8px; display: flex; justify-content: space-between;">
                <span>Selected Size:</span>
                <strong style="color: #6C4DF6;" id="selected-size-label"><%= !activeSize.isEmpty() ? activeSize : "N/A" %></strong>
            </div>
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>Availability:</span>
                <strong id="product-stock-qty" style="color: #10b981;"><%= !activeSize.isEmpty() ? activeStock + " items left" : "Out of Stock" %></strong>
            </div>
        </div>

        <!-- QUANTITY -->
        <div class="quantity-section">
            <h3>Quantity</h3>
            <input type="number" value="1" min="1" id="qty-input">
        </div>

        <!-- POLICIES -->
        <div class="product-policies">
            <div class="policy-item">
                <i class="fa-solid fa-truck"></i>
                <div>
                    <strong>Free Delivery</strong>
                    <p>On orders above ₹499. Delivered in 3-5 days.</p>
                </div>
            </div>
            <div class="policy-item">
                <i class="fa-solid fa-hand-holding-dollar"></i>
                <div>
                    <strong>Cash on Delivery (COD)</strong>
                    <p>Available for this item with no extra charge.</p>
                </div>
            </div>
            <div class="policy-item">
                <i class="fa-solid fa-rotate-left"></i>
                <div>
                    <strong>14-Day Return Policy</strong>
                    <p>Easy return & exchange if not satisfied.</p>
                </div>
            </div>
        </div>

        <!-- BUTTONS -->
        <div class="details-buttons">
            <form action="${pageContext.request.contextPath}/cart" method="post" id="add-to-cart-form" style="display:inline-block;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                <input type="hidden" name="size" id="selected-size" value="<%= activeSize %>">
                <input type="hidden" name="quantity" id="selected-qty" value="1">
                <button type="submit" id="add-to-cart-btn" class="primary-btn outline-btn" <%= (sizes != null && !sizes.isEmpty() && totalStock <= 0) ? "disabled style='background:#ccc; cursor:not-allowed;'" : "" %>>
                    Add To Cart
                </button>
            </form>

            <form action="${pageContext.request.contextPath}/cart" method="post" id="buy-now-form" style="display:inline-block;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                <input type="hidden" name="size" id="buy-now-size" value="<%= activeSize %>">
                <input type="hidden" name="quantity" id="buy-now-qty" value="1">
                <input type="hidden" name="buyNow" value="true">
                <button type="submit" id="buy-now-btn" class="primary-btn buy-now-btn" <%= (sizes != null && !sizes.isEmpty() && totalStock <= 0) ? "disabled style='background:#ccc; cursor:not-allowed;'" : "" %>>
                    Buy Now
                </button>
            </form>

            <form action="${pageContext.request.contextPath}/wishlist" method="post" style="display:inline-block;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                <button type="submit" class="wishlist-btn">
                    <i class="fa-regular fa-heart"></i>
                </button>
            </form>
        </div>

    </div>

</div>

</section>

<!-- ========================================= -->
<!-- PRODUCT REVIEWS & RATINGS SECTION -->
<!-- ========================================= -->
<section class="reviews-section">
    <div class="container">
        <h2 class="reviews-section-title">Customer Reviews & Ratings</h2>

        <%
        String reviewSuccess = (String) session.getAttribute("reviewSuccessMsg");
        String reviewError = (String) session.getAttribute("reviewErrorMsg");
        if (reviewSuccess != null) {
            session.removeAttribute("reviewSuccessMsg");
        %>
            <div class="review-alert alert-success">
                <i class="fa-solid fa-circle-check"></i> <%= reviewSuccess %>
            </div>
        <% } %>
        <%
        if (reviewError != null) {
            session.removeAttribute("reviewErrorMsg");
        %>
            <div class="review-alert alert-danger">
                <i class="fa-solid fa-circle-exclamation"></i> <%= reviewError %>
            </div>
        <% } %>

        <%
        Integer totalReviewsObj = (Integer) request.getAttribute("totalReviews");
        int totalReviews = totalReviewsObj != null ? totalReviewsObj : 0;
        
        Double averageRatingObj = (Double) request.getAttribute("averageRating");
        double averageRating = averageRatingObj != null ? averageRatingObj : 0.0;
        
        Map<Integer, Integer> dist = (Map<Integer, Integer>) request.getAttribute("ratingDistribution");
        %>
        <div class="reviews-summary-container">
            <!-- Left: Avg Rating -->
            <div class="avg-rating-box">
                <div class="avg-rating-value">
                    <%= averageRating %> <span class="summary-star">★</span>
                </div>
                <div class="avg-rating-count">
                    Based on <%= totalReviews %> Reviews
                </div>
            </div>

            <!-- Right: Rating Distribution -->
            <div class="rating-dist-box">
                <%
                for (int i = 5; i >= 1; i--) {
                    int count = dist != null ? dist.getOrDefault(i, 0) : 0;
                    int percent = totalReviews > 0 ? (count * 100) / totalReviews : 0;
                %>
                    <div class="dist-row">
                        <span class="dist-label"><%= i %> ★</span>
                        <div class="dist-bar-wrapper">
                            <div class="dist-bar-fill" style="width: <%= percent %>%;"></div>
                        </div>
                        <span class="dist-count"><%= count %></span>
                    </div>
                <% } %>
            </div>
        </div>

        <div class="reviews-layout">
            <!-- Left Panel: Reviews List & Sort -->
            <div class="reviews-list-panel">
                <div class="reviews-header">
                    <h3>All Reviews (<%= totalReviews %>)</h3>
                    
                    <form action="${pageContext.request.contextPath}/product-details" method="get" id="review-sort-form" class="sort-form">
                        <input type="hidden" name="id" value="<%= product.getProductId() %>">
                        <label for="sortBy">Sort by:</label>
                        <select name="sortBy" id="sortBy" onchange="document.getElementById('review-sort-form').submit();">
                            <option value="newest" <%= "newest".equals(request.getAttribute("currentSort")) ? "selected" : "" %>>Newest First</option>
                            <option value="oldest" <%= "oldest".equals(request.getAttribute("currentSort")) ? "selected" : "" %>>Oldest First</option>
                            <option value="highest" <%= "highest".equals(request.getAttribute("currentSort")) ? "selected" : "" %>>Highest Rating</option>
                            <option value="lowest" <%= "lowest".equals(request.getAttribute("currentSort")) ? "selected" : "" %>>Lowest Rating</option>
                        </select>
                    </form>
                </div>

                <div class="reviews-list">
                    <%
                    List<ProductReview> reviewsList = (List<ProductReview>) request.getAttribute("reviews");
                    if (reviewsList != null && !reviewsList.isEmpty()) {
                        for (ProductReview r : reviewsList) {
                    %>
                        <div class="review-card">
                            <div class="review-card-header">
                                <div class="reviewer-meta">
                                    <span class="reviewer-name"><%= com.hidrip.util.XSSUtils.escapeHtml(r.getReviewerName()) %></span>
                                    <% if (r.isVerifiedPurchase()) { %>
                                        <span class="verified-badge"><i class="fa-solid fa-circle-check"></i> Verified Purchase</span>
                                    <% } %>
                                </div>
                                <span class="review-date">
                                    <%= new java.text.SimpleDateFormat("dd MMM yyyy").format(r.getCreatedAt()) %>
                                </span>
                            </div>

                            <div class="review-stars">
                                <% for (int i = 1; i <= 5; i++) { %>
                                    <i class="<%= i <= r.getRating() ? "fa-solid" : "fa-regular" %> fa-star"></i>
                                <% } %>
                                <span class="review-card-title"><%= com.hidrip.util.XSSUtils.escapeHtml(r.getReviewTitle()) %></span>
                            </div>

                            <p class="review-text"><%= com.hidrip.util.XSSUtils.escapeHtml(r.getReviewText()) %></p>
                            
                            <% if (r.getUpdatedAt() != null) { %>
                                <span class="review-edited-tag">(Edited: <%= new java.text.SimpleDateFormat("dd MMM yyyy").format(r.getUpdatedAt()) %>)</span>
                            <% } %>
                        </div>
                    <%
                        }
                    } else {
                    %>
                        <div class="no-reviews-placeholder">
                            <i class="fa-regular fa-comments"></i>
                            <p>No active reviews for this product yet. Be the first to buy and review!</p>
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Right Panel: Write/Edit Review Form -->
            <div class="reviews-form-panel">
                <%
                User loggedUser = (User) session.getAttribute("loggedInUser");
                ProductReview userReview = (ProductReview) request.getAttribute("userReview");
                Boolean isVerifiedVal = (Boolean) request.getAttribute("isVerifiedPurchaser");
                boolean isVerified = isVerifiedVal != null ? isVerifiedVal : false;

                if (loggedUser == null) {
                %>
                    <div class="form-placeholder">
                        <i class="fa-solid fa-lock"></i>
                        <h4>Want to review?</h4>
                        <p>Please <a href="${pageContext.request.contextPath}/login" class="login-inline-link">log in</a> to share your feedback.</p>
                    </div>
                <%
                } else if (!isVerified) {
                %>
                    <div class="form-placeholder">
                        <i class="fa-solid fa-circle-xmark" style="color: #ef4444;"></i>
                        <h4>Review Restricted</h4>
                        <p>Only verified purchasers who have completed an order and had it <strong>DELIVERED</strong> can leave reviews for this product.</p>
                    </div>
                <%
                } else {
                    // User is logged in and is a verified purchaser
                    if (userReview == null) {
                %>
                        <!-- ADD REVIEW FORM -->
                        <div class="review-form-box">
                            <h3>Write a Product Review</h3>
                            <p class="form-subtitle">Share your verified purchase experience with other customers.</p>
                            
                            <form action="${pageContext.request.contextPath}/product-reviews" method="post" class="review-form">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                <input type="hidden" name="action" value="add">

                                <div class="form-group">
                                    <label>Overall Rating</label>
                                    <div class="star-rating-selector">
                                        <input type="radio" id="star5" name="rating" value="5" required /><label for="star5" title="5 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="star4" name="rating" value="4" /><label for="star4" title="4 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="star3" name="rating" value="3" /><label for="star3" title="3 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="star2" name="rating" value="2" /><label for="star2" title="2 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="star1" name="rating" value="1" /><label for="star1" title="1 star"><i class="fa-solid fa-star"></i></label>
                                    </div>
                                </div>

                                <div class="form-group">
                                    <label for="reviewTitle">Review Title</label>
                                    <input type="text" id="reviewTitle" name="reviewTitle" placeholder="e.g. Excellent quality, highly recommended" minlength="3" maxlength="150" required>
                                </div>

                                <div class="form-group">
                                    <label for="reviewText">Review Comments</label>
                                    <textarea id="reviewText" name="reviewText" rows="6" placeholder="Write your detailed comments about fit, comfort, and fabric quality here..." minlength="10" maxlength="2000" required></textarea>
                                </div>

                                <button type="submit" class="submit-review-btn">Submit Review</button>
                            </form>
                        </div>
                <%
                    } else {
                %>
                        <!-- CURRENT USER REVIEW (OWNED STATE) -->
                        <div class="user-review-owned-box" id="user-review-summary-box">
                            <div class="owned-header">
                                <h3>Your Review</h3>
                                <span class="verified-badge"><i class="fa-solid fa-circle-check"></i> Verified Purchase</span>
                            </div>
                            
                            <div class="review-stars" style="margin: 12px 0;">
                                <% for (int i = 1; i <= 5; i++) { %>
                                    <i class="<%= i <= userReview.getRating() ? "fa-solid" : "fa-regular" %> fa-star"></i>
                                <% } %>
                                <span class="review-card-title" style="margin-left: 6px;"><%= com.hidrip.util.XSSUtils.escapeHtml(userReview.getReviewTitle()) %></span>
                            </div>
                            
                            <p class="review-text" style="font-size: 14px; margin-bottom: 20px;"><%= com.hidrip.util.XSSUtils.escapeHtml(userReview.getReviewText()) %></p>
                            
                            <div class="owned-actions">
                                <button type="button" class="btn-edit-toggle" onclick="toggleEditReviewForm(true)">
                                    <i class="fa-solid fa-pen-to-square"></i> Edit
                                </button>
                                
                                <form action="${pageContext.request.contextPath}/product-reviews" method="post" style="display:inline;" onsubmit="return confirm('Delete this review?\n\nThis action cannot be undone.');">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="reviewId" value="<%= userReview.getReviewId() %>">
                                    <input type="hidden" name="action" value="delete">
                                    <button type="submit" class="btn-delete-review">
                                        <i class="fa-solid fa-trash-can"></i> Delete
                                    </button>
                                </form>
                            </div>
                        </div>

                        <!-- EDIT REVIEW FORM (HIDDEN BY DEFAULT) -->
                        <div class="review-form-box" id="user-review-edit-box" style="display: none;">
                            <div class="owned-header">
                                <h3>Edit Your Review</h3>
                                <button type="button" class="btn-edit-cancel" onclick="toggleEditReviewForm(false)">Cancel</button>
                            </div>
                            
                            <form action="${pageContext.request.contextPath}/product-reviews" method="post" class="review-form" style="margin-top: 15px;">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="reviewId" value="<%= userReview.getReviewId() %>">
                                <input type="hidden" name="action" value="update">

                                <div class="form-group">
                                    <label>Overall Rating</label>
                                    <div class="star-rating-selector">
                                        <input type="radio" id="edit-star5" name="rating" value="5" <%= userReview.getRating() == 5 ? "checked" : "" %> required /><label for="edit-star5" title="5 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="edit-star4" name="rating" value="4" <%= userReview.getRating() == 4 ? "checked" : "" %> /><label for="edit-star4" title="4 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="edit-star3" name="rating" value="3" <%= userReview.getRating() == 3 ? "checked" : "" %> /><label for="edit-star3" title="3 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="edit-star2" name="rating" value="2" <%= userReview.getRating() == 2 ? "checked" : "" %> /><label for="edit-star2" title="2 stars"><i class="fa-solid fa-star"></i></label>
                                        <input type="radio" id="edit-star1" name="rating" value="1" <%= userReview.getRating() == 1 ? "checked" : "" %> /><label for="edit-star1" title="1 star"><i class="fa-solid fa-star"></i></label>
                                    </div>
                                </div>

                                <div class="form-group">
                                    <label for="editReviewTitle">Review Title</label>
                                    <input type="text" id="editReviewTitle" name="reviewTitle" value="<%= com.hidrip.util.XSSUtils.escapeHtml(userReview.getReviewTitle()) %>" minlength="3" maxlength="150" required>
                                </div>

                                <div class="form-group">
                                    <label for="editReviewText">Review Comments</label>
                                    <textarea id="editReviewText" name="reviewText" rows="6" minlength="10" maxlength="2000" required><%= com.hidrip.util.XSSUtils.escapeHtml(userReview.getReviewText()) %></textarea>
                                </div>

                                <button type="submit" class="submit-review-btn">Update Review</button>
                            </form>
                        </div>
                <%
                    }
                }
                %>
            </div>
        </div>
    </div>
</section>

<script>
    function toggleEditReviewForm(show) {
        var summaryBox = document.getElementById("user-review-summary-box");
        var editBox = document.getElementById("user-review-edit-box");
        if (show) {
            summaryBox.style.display = "none";
            editBox.style.display = "block";
        } else {
            summaryBox.style.display = "block";
            editBox.style.display = "none";
        }
    }
</script>

<!-- ========================================= -->
<!-- RECOMMENDATION SECTIONS -->
<!-- ========================================= -->

<!-- 1. RECENTLY VIEWED PRODUCTS -->
<%
List<Product> recentlyViewed = (List<Product>) request.getAttribute("recentlyViewedProducts");
if (recentlyViewed != null && !recentlyViewed.isEmpty()) {
%>
<section class="recommendations-section">
    <div class="container">
        <h2 class="section-title-rec">Recently Viewed</h2>
        <div class="carousel-wrapper">
            <button type="button" class="carousel-btn carousel-btn-prev"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="carousel-container">
                <div class="carousel-track">
                    <%
                    for (Product p : recentlyViewed) {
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

<!-- 2. RELATED PRODUCTS -->
<%
List<Product> relatedRecs = (List<Product>) request.getAttribute("relatedProducts");
if (relatedRecs != null && !relatedRecs.isEmpty()) {
%>
<section class="recommendations-section">
    <div class="container">
        <h2 class="section-title-rec">Related Products</h2>
        <div class="carousel-wrapper">
            <button type="button" class="carousel-btn carousel-btn-prev"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="carousel-container">
                <div class="carousel-track">
                    <%
                    for (Product p : relatedRecs) {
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

<!-- 3. CUSTOMERS ALSO BOUGHT -->
<%
List<Product> alsoBought = (List<Product>) request.getAttribute("alsoBoughtProducts");
if (alsoBought != null && !alsoBought.isEmpty()) {
%>
<section class="recommendations-section">
    <div class="container">
        <h2 class="section-title-rec">Customers Also Bought</h2>
        <div class="carousel-wrapper">
            <button type="button" class="carousel-btn carousel-btn-prev"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="carousel-container">
                <div class="carousel-track">
                    <%
                    for (Product p : alsoBought) {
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

<!-- ========================================= -->
<!-- FOOTER -->
<!-- ========================================= -->
<jsp:include page="partials/footer.jsp" />

<script>
    function changeImage(element) {
        document.getElementById("mainProductImg").src = element.src;
        document.querySelectorAll(".thumbnail-images img").forEach(img => img.classList.remove("active-thumb"));
        element.classList.add("active-thumb");
    }

    document.addEventListener("DOMContentLoaded", function() {
        const sizeBtns = document.querySelectorAll(".size-btn");
        const hiddenSizeInput = document.getElementById("selected-size");
        const hiddenBuyNowSizeInput = document.getElementById("buy-now-size");

        sizeBtns.forEach(btn => {
            btn.addEventListener("click", function() {
                if (this.disabled) return;
                sizeBtns.forEach(b => b.classList.remove("active"));
                this.classList.add("active");
                const selectedVal = this.getAttribute("data-size");
                const skuVal = this.getAttribute("data-sku");
                const stockVal = parseInt(this.getAttribute("data-stock"), 10);
                
                if (hiddenSizeInput) hiddenSizeInput.value = selectedVal;
                if (hiddenBuyNowSizeInput) hiddenBuyNowSizeInput.value = selectedVal;

                const sizeLabelEl = document.getElementById("selected-size-label");
                if (sizeLabelEl) sizeLabelEl.innerText = selectedVal;

                const skuEl = document.getElementById("product-sku");
                if (skuEl) skuEl.innerText = skuVal;

                const stockEl = document.getElementById("product-stock-qty");
                const addToCartBtn = document.getElementById("add-to-cart-btn");
                const buyNowBtn = document.getElementById("buy-now-btn");

                if (stockEl) {
                    if (isNaN(stockVal) || stockVal <= 0) {
                        stockEl.innerText = "Out of Stock";
                        stockEl.style.color = "#ef4444";
                        
                        if (addToCartBtn) {
                            addToCartBtn.disabled = true;
                            addToCartBtn.innerText = "Out Of Stock";
                            addToCartBtn.style.background = "#cbd5e1";
                            addToCartBtn.style.color = "#94a3b8";
                            addToCartBtn.style.borderColor = "#cbd5e1";
                            addToCartBtn.style.cursor = "not-allowed";
                        }
                        if (buyNowBtn) {
                            buyNowBtn.disabled = true;
                            buyNowBtn.innerText = "Out Of Stock";
                            buyNowBtn.style.background = "#cbd5e1";
                            buyNowBtn.style.color = "#94a3b8";
                            buyNowBtn.style.borderColor = "#cbd5e1";
                            buyNowBtn.style.cursor = "not-allowed";
                        }
                    } else {
                        if (stockVal <= 5) {
                            stockEl.innerText = "Only " + stockVal + " items left (Low Stock)";
                            stockEl.style.color = "#f97316";
                        } else {
                            stockEl.innerText = stockVal + " items left";
                            stockEl.style.color = "#10b981";
                        }
                        
                        if (addToCartBtn) {
                            addToCartBtn.disabled = false;
                            addToCartBtn.innerText = "Add To Cart";
                            addToCartBtn.style.background = "";
                            addToCartBtn.style.color = "";
                            addToCartBtn.style.borderColor = "";
                            addToCartBtn.style.cursor = "";
                        }
                        if (buyNowBtn) {
                            buyNowBtn.disabled = false;
                            buyNowBtn.innerText = "Buy Now";
                            buyNowBtn.style.background = "";
                            buyNowBtn.style.color = "";
                            buyNowBtn.style.borderColor = "";
                            buyNowBtn.style.cursor = "";
                        }
                    }
                }
            });
        });

        const qtyInput = document.getElementById("qty-input");
        const hiddenQtyInput = document.getElementById("selected-qty");
        const hiddenBuyNowQtyInput = document.getElementById("buy-now-qty");
        
        if (qtyInput) {
            qtyInput.addEventListener("change", function() {
                const qtyVal = this.value;
                if (hiddenQtyInput) hiddenQtyInput.value = qtyVal;
                if (hiddenBuyNowQtyInput) hiddenBuyNowQtyInput.value = qtyVal;
            });
            qtyInput.addEventListener("keyup", function() {
                const qtyVal = this.value;
                if (hiddenQtyInput) hiddenQtyInput.value = qtyVal;
                if (hiddenBuyNowQtyInput) hiddenBuyNowQtyInput.value = qtyVal;
            });
        }

        // Initialize button states based on currently active/default size chip
        const activeSizeBtn = document.querySelector(".size-btn.active") || document.querySelector(".size-btn");
        if (activeSizeBtn) {
            activeSizeBtn.click();
        }
    });
</script>

</body>
</html>