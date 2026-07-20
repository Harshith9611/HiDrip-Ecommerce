<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.CartItem" %>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>HiDrip - Cart</title>



<!-- ========================================= -->
<!-- GLOBAL CSS -->
<!-- ========================================= -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/style.css">



<!-- ========================================= -->
<!-- PAGE CSS -->
<!-- ========================================= -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/cart.css">



<!-- ========================================= -->
<!-- FONT AWESOME -->
<!-- ========================================= -->

<link rel="stylesheet"
href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

</head>



<body>



<!-- ========================================= -->
<!-- NAVBAR -->
<!-- ========================================= -->

<jsp:include page="partials/navbar.jsp" />





<!-- ========================================= -->
<!-- CART SECTION -->
<!-- ========================================= -->

<section class="cart-section">

<div class="container">



<h1 class="cart-title">

    Shopping Cart

</h1>





<%
List<CartItem> cartItems =
(List<CartItem>)
request.getAttribute("cartItems");



Double totalAmount =
(Double)
request.getAttribute("cartTotal");



if(totalAmount == null){

    totalAmount = 0.0;
}
%>





<%
if(cartItems == null || cartItems.isEmpty()){
%>



<!-- ========================================= -->
<!-- EMPTY CART -->
<!-- ========================================= -->

<div class="empty-cart">

    <i class="fa-solid fa-cart-shopping"></i>

    <h2>Your Cart is Empty</h2>

    <p>

        Add some amazing products to your cart.

    </p>

    <a href="${pageContext.request.contextPath}/products"
       class="primary-btn">

        Continue Shopping

    </a>

</div>



<%
}
else{
%>





<!-- ========================================= -->
<!-- CART CONTAINER -->
<!-- ========================================= -->

<div class="cart-container">





<!-- ========================================= -->
<!-- CART ITEMS -->
<!-- ========================================= -->

<div class="cart-items">


<%
for(CartItem item : cartItems){

    double total =
            item.getTotalPrice();
%>





<!-- ========================================= -->
<!-- CART CARD -->
<!-- ========================================= -->

<div class="cart-card">



    <!-- PRODUCT IMAGE -->

    <div class="cart-image">

        <img src="${pageContext.request.contextPath}/<%= item.getProduct().getImageUrl() %>"

             alt="Product Image">

    </div>





    <!-- PRODUCT INFO -->

    <div class="cart-info">



        <!-- BRAND -->

        <p class="cart-brand">

            <%= com.hidrip.util.XSSUtils.escapeHtml(item.getProduct().getBrand()) %>

        </p>





        <!-- PRODUCT TITLE -->

        <h2>

            <%= com.hidrip.util.XSSUtils.escapeHtml(item.getProduct().getProductName()) %>

        </h2>

        <p class="cart-size" style="font-size: 13px; color: #64748b; margin-top: 4px; margin-bottom: 8px;">
            Size: <strong><%= com.hidrip.util.XSSUtils.escapeHtml(item.getSizeLabel() != null ? item.getSizeLabel() : "M") %></strong>
        </p>





        <!-- PRICE -->

        <p class="cart-price">

            ₹<%= (int)total %>

        </p>





        <!-- QUANTITY CONTROLS -->

        <div class="quantity-controls">



            <!-- DECREASE -->
            <form action="${pageContext.request.contextPath}/cart" method="post" style="display:inline;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="decrease">
                <input type="hidden" name="cartItemId" value="<%= item.getCartItemId() %>">
                <button type="submit" class="qty-btn" style="border:none; cursor:pointer;">-</button>
            </form>

            <!-- QUANTITY -->
            <span class="qty-value">
                <%= item.getQuantity() %>
            </span>

            <!-- INCREASE -->
            <form action="${pageContext.request.contextPath}/cart" method="post" style="display:inline;">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="increase">
                <input type="hidden" name="cartItemId" value="<%= item.getCartItemId() %>">
                <button type="submit" class="qty-btn" style="border:none; cursor:pointer;">+</button>
            </form>

        </div>

    </div>





    <!-- REMOVE -->
    <div class="cart-remove">
        <form action="${pageContext.request.contextPath}/cart" method="post" style="display:inline;">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="remove">
            <input type="hidden" name="cartItemId" value="<%= item.getCartItemId() %>">
            <button type="submit">
                <i class="fa-solid fa-trash"></i>
            </button>
        </form>
    </div>

</div>


<%
}
%>

</div>





<!-- ========================================= -->
<!-- ORDER SUMMARY -->
<!-- ========================================= -->

<div class="cart-summary">



    <h2>Order Summary</h2>





    <div class="summary-row">

        <span>Total Items</span>

        <span>

            <%= cartItems.size() %>

        </span>

    </div>





    <%
    double delivery = com.hidrip.util.PricingUtil.calculateDeliveryFee(totalAmount);
    double finalTotal = com.hidrip.util.PricingUtil.calculateFinalAmount(totalAmount, delivery, 0.0);
    %>
    <div class="summary-row">
        <span>Delivery</span>
        <span>
            <%= delivery == 0.0 ? "FREE" : "₹" + (int)delivery %>
        </span>
    </div>

    <hr>

    <div class="summary-row total-row">
        <span>Total</span>
        <span>
            ₹<%= (int)finalTotal %>
        </span>
    </div>




<a href="${pageContext.request.contextPath}/checkout"
   class="checkout-btn">

    Proceed To Checkout

</a>

</div>

</div>

<%
}
%>

</div>

</section>





<!-- ========================================= -->
<!-- FOOTER -->
<!-- ========================================= -->

<jsp:include page="partials/footer.jsp" />



</body>
</html>