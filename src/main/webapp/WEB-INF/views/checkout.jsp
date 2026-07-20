<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="java.util.List" %>
<%@ page import="com.hidrip.model.CartItem" %>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>HiDrip - Checkout</title>



<!-- ========================================= -->
<!-- GLOBAL CSS -->
<!-- ========================================= -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/style.css">



<!-- ========================================= -->
<!-- PAGE CSS -->
<!-- ========================================= -->

<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/checkout.css">
<link rel="stylesheet"
href="${pageContext.request.contextPath}/assets/css/coupon.css">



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
<!-- CHECKOUT SECTION -->
<!-- ========================================= -->

<section class="checkout-section">

<div class="container">



<h1 class="checkout-title">

    Checkout

</h1>





<%
List<CartItem> cartItems = (List<CartItem>) request.getAttribute("cartItems");
Double cartTotal = (Double) request.getAttribute("cartTotal");
if(cartTotal == null){
    cartTotal = 0.0;
}

com.hidrip.model.Coupon appliedC = (com.hidrip.model.Coupon) session.getAttribute("appliedCoupon");
Double discount = (Double) session.getAttribute("couponDiscount");
if (discount == null) discount = 0.0;

double deliveryFee = com.hidrip.util.PricingUtil.calculateDeliveryFee(cartTotal);
double finalPayableVal = com.hidrip.util.PricingUtil.calculateFinalAmount(cartTotal, deliveryFee, discount);

String successMsg = (String) session.getAttribute("couponSuccessMessage");
String errorMsg = (String) session.getAttribute("couponError");

// Clear display flags to avoid repeating on page refresh
session.removeAttribute("couponSuccessMessage");
session.removeAttribute("couponError");
%>





<div class="checkout-container">





<!-- ========================================= -->
<!-- SHIPPING FORM -->
<!-- ========================================= -->

<div class="checkout-form">



    <h2>

        Delivery Information

    </h2>





    <form id="checkout-main-form" action="${pageContext.request.contextPath}/checkout"
          method="post">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <input type="hidden" id="razorpayOrderId" name="razorpayOrderId" value="">
        <input type="hidden" id="razorpayPaymentId" name="razorpayPaymentId" value="">
        <input type="hidden" id="razorpaySignature" name="razorpaySignature" value="">



        <!-- ADDRESS -->

        <div class="form-group">

            <label>

                Delivery Address

            </label>

            <textarea name="address"
                      required
                      placeholder="Enter full delivery address"></textarea>

        </div>





        <!-- PAYMENT METHOD -->

        <div class="form-group">

            <label>

                Payment Method

            </label>





            <select name="paymentMethod" id="paymentMethodSelect"
                    required>
                <option value="COD">
                    Cash On Delivery
                </option>
                <option value="UPI_QR">
                    UPI QR Payment
                </option>
                <option value="RAZORPAY">
                    Razorpay (Card, UPI, Netbanking)
                </option>
            </select>
        </div>

        <!-- UPI QR PAYMENT PANEL (PHASE 6.8 & 6.8.1) -->
        <div id="upi-qr-panel" style="display: none; margin-top: 25px; margin-bottom: 30px;">
            <div class="upi-qr-card-wrapper">
                <div class="upi-qr-header">
                    <h3>UPI QR Payment</h3>
                    <span class="upi-badge">Secure Instant Scan</span>
                </div>
                
                <!-- QR Code Frame with Hover Scale & Scanning Line -->
                <div class="qr-code-frame">
                    <img src="${pageContext.request.contextPath}/assets/images/payments/upi-qr.png" alt="UPI Merchant QR Code" class="qr-image">
                    <div class="qr-scanner-line"></div>
                </div>
                
                <!-- Merchant Details Info Rows with Icons -->
                <div class="merchant-details-list">
                    <div class="merchant-detail-row">
                        <span class="merchant-detail-label">
                            <i class="fa-solid fa-shop"></i> Merchant
                        </span>
                        <span class="merchant-detail-value">HiDrip Store</span>
                    </div>
                    <div class="merchant-detail-row">
                        <span class="merchant-detail-label">
                            <i class="fa-solid fa-wallet"></i> UPI ID
                        </span>
                        <span class="merchant-detail-value upi-code">hidripstore@okaxis</span>
                    </div>
                    <div class="merchant-detail-row">
                        <span class="merchant-detail-label">
                            <i class="fa-solid fa-money-bill-wave"></i> Amount
                        </span>
                        <span class="merchant-detail-value amount">₹<%= (int)finalPayableVal %></span>
                    </div>
                </div>

                <!-- Supported Apps Grid -->
                <span class="apps-title">Supported UPI Apps</span>
                <div class="apps-grid">
                    <div class="app-chip">
                        <img src="${pageContext.request.contextPath}/assets/images/payments/apps/gpay.png" alt="Google Pay" class="app-logo">
                        <span class="app-name">Google Pay</span>
                    </div>
                    <div class="app-chip">
                        <img src="${pageContext.request.contextPath}/assets/images/payments/apps/phonepe.png" alt="PhonePe" class="app-logo">
                        <span class="app-name">PhonePe</span>
                    </div>
                    <div class="app-chip">
                        <img src="${pageContext.request.contextPath}/assets/images/payments/apps/paytm.png" alt="Paytm" class="app-logo">
                        <span class="app-name">Paytm</span>
                    </div>
                    <div class="app-chip">
                        <img src="${pageContext.request.contextPath}/assets/images/payments/apps/bhim.png" alt="BHIM" class="app-logo">
                        <span class="app-name">BHIM</span>
                    </div>
                </div>

                <!-- Payment Confirmation Checkbox Card -->
                <div class="completion-checkbox-card">
                    <label>
                        <input type="checkbox" id="upiPaymentCompleted">
                        <span class="checkbox-box"></span>
                        <span class="checkbox-text">I have completed the payment of ₹<%= (int)finalPayableVal %> via UPI.</span>
                    </label>
                </div>
            </div>
        </div>

        <!-- PLACE ORDER -->
        <div class="place-order-btn-wrapper">
            <button type="submit"
                    id="placeOrderBtn"
                    class="place-order-btn">
                Place Order
            </button>
        </div>

    </form>

</div>





<!-- ========================================= -->
<!-- ORDER SUMMARY -->
<!-- ========================================= -->

<div class="checkout-summary">



    <h2>

        Order Summary

    </h2>





<%
if(cartItems != null){

    for(CartItem item : cartItems){
%>





    <!-- PRODUCT -->

    <div class="summary-item">



        <div>

            <p class="summary-product-name">

                <%= item.getProduct()
                        .getProductName() %>

            </p>





            <small>

                Size: <%= item.getSizeLabel() != null ? item.getSizeLabel() : "M" %> | Qty:
                <%= item.getQuantity() %>

            </small>

        </div>





        <span>

            ₹<%= (int)item.getTotalPrice() %>

        </span>

    </div>





<%
    }
}
%>





    <hr>

    <%
    // Session attributes are retrieved early at the top of the page
    %>

    <% if (successMsg != null) { %>
        <div class="coupon-alert coupon-alert-success">
            <i class="fa-solid fa-circle-check"></i> <%= com.hidrip.util.XSSUtils.escapeHtml(successMsg) %>
        </div>
    <% } %>
    <% if (errorMsg != null) { %>
        <div class="coupon-alert coupon-alert-error">
            <i class="fa-solid fa-circle-xmark"></i> <%= com.hidrip.util.XSSUtils.escapeHtml(errorMsg) %>
        </div>
    <% } %>

    <% if (appliedC != null) { %>
        <div class="applied-coupon-badge">
            <i class="fa-solid fa-tag"></i> <%= appliedC.getCouponCode() %> (Applied)
            <a href="${pageContext.request.contextPath}/apply-coupon" class="remove-coupon-link">Remove</a>
        </div>
    <% } %>

    <% if (appliedC == null) { %>
        <div class="promo-container">
            <p class="promo-title">Have a promo code?</p>
            <form id="coupon-apply-form" action="${pageContext.request.contextPath}/apply-coupon" method="post" class="promo-form-group">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="text" id="coupon-code-input" name="couponCode" placeholder="Enter promo code" required class="promo-input">
                <button type="submit" class="promo-btn">Apply</button>
            </form>
        </div>
    <% } %>

    <!-- TOTAL BREAKDOWN -->
    <div style="margin-top: 25px;">
        <div class="summary-total" style="font-size: 14px; font-weight: normal; color: #4b5563; margin-bottom: 8px; display: flex; justify-content: space-between;">
            <span>Cart Subtotal</span>
            <span>₹<%= cartTotal.intValue() %></span>
        </div>
        <% if (appliedC != null) { %>
            <div class="summary-total summary-discount-row" style="font-size: 14px; margin-bottom: 8px; display: flex; justify-content: space-between; color: #059669;">
                <span>Coupon Discount (<%= appliedC.getCouponCode() %>)</span>
                <span>- ₹<%= discount.intValue() %></span>
            </div>
        <% } %>
        <%
        // Pricing variables are calculated early at the top of the page
        %>
        <div class="summary-total" style="font-size: 14px; font-weight: normal; color: #4b5563; margin-bottom: 8px; display: flex; justify-content: space-between;">
            <span>Delivery Fee</span>
            <span><%= deliveryFee == 0.0 ? "FREE" : "₹" + (int)deliveryFee %></span>
        </div>
        <hr style="margin: 15px 0;">
        <div class="summary-total" style="font-size: 18px; font-weight: 800; color: #111827; display: flex; justify-content: space-between;">
            <span>Final Payable</span>
            <span>₹<%= (int)finalPayableVal %></span>
        </div>
    </div>

</div>

</div>

</div>

</section>

<!-- ========================================= -->
<!-- FOOTER -->
<!-- ========================================= -->
<jsp:include page="partials/footer.jsp" />

<script src="${pageContext.request.contextPath}/assets/js/coupon.js"></script>
<script src="https://checkout.razorpay.com/v1/checkout.js"></script>
<script>
document.addEventListener("DOMContentLoaded", function() {
    var form = document.getElementById("checkout-main-form");
    var select = document.getElementById("paymentMethodSelect");
    var upiPanel = document.getElementById("upi-qr-panel");
    var upiCheckbox = document.getElementById("upiPaymentCompleted");
    var placeOrderBtn = document.getElementById("placeOrderBtn");

    function updatePaymentMethodState() {
        if (select.value === "UPI_QR") {
            upiPanel.style.display = "block";
            placeOrderBtn.disabled = !upiCheckbox.checked;
        } else {
            upiPanel.style.display = "none";
            upiCheckbox.checked = false;
            placeOrderBtn.disabled = false;
        }
    }

    select.addEventListener("change", updatePaymentMethodState);
    upiCheckbox.addEventListener("change", function() {
        if (select.value === "UPI_QR") {
            placeOrderBtn.disabled = !upiCheckbox.checked;
        }
    });

    // Run initial state setup
    updatePaymentMethodState();

    form.addEventListener("submit", function(e) {
        if (select.value === "RAZORPAY") {
            var rzpPaymentIdVal = document.getElementById("razorpayPaymentId").value;
            if (!rzpPaymentIdVal) {
                e.preventDefault();
                
                fetch("${pageContext.request.contextPath}/create-razorpay-order?csrfToken=" + encodeURIComponent("${sessionScope.csrfToken}"), {
                    method: "POST"
                })
                .then(function(res) {
                    if (!res.ok) {
                        throw new Error("Unable to create Razorpay Order");
                    }
                    return res.json();
                })
                .then(function(data) {
                    if (data.success) {
                        var options = {
                            "key": data.keyId,
                            "amount": data.amount,
                            "currency": "INR",
                            "name": "HiDrip",
                            "description": "Order Payment",
                            "order_id": data.orderId,
                            "handler": function (response){
                                document.getElementById("razorpayOrderId").value = response.razorpay_order_id;
                                document.getElementById("razorpayPaymentId").value = response.razorpay_payment_id;
                                document.getElementById("razorpaySignature").value = response.razorpay_signature;
                                form.submit();
                            },
                            "prefill": {
                                "name": data.customerName,
                                "email": data.customerEmail,
                                "contact": data.customerPhone
                            },
                            "theme": {
                                "color": "#7c3aed"
                            },
                            "modal": {
                                "ondismiss": function() {
                                    alert("Payment cancelled by customer.");
                                }
                            }
                        };
                        var rzp = new Razorpay(options);
                        rzp.open();
                    } else {
                        alert("Error: " + data.error);
                    }
                })
                .catch(function(err) {
                    console.error(err);
                    alert("An error occurred while initiating payment: " + err.message);
                });
            }
        }
    });
});
</script>

</body>
</html>