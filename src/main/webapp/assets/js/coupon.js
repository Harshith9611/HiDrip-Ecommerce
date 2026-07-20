/**
 * HiDrip Coupon Client Script
 * Handles basic length validation and client-side character filtering.
 */
document.addEventListener("DOMContentLoaded", () => {
    const couponInput = document.getElementById("coupon-code-input");
    const couponForm = document.getElementById("coupon-apply-form");

    if (couponInput) {
        // Automatically uppercase coupon code inputs
        couponInput.addEventListener("input", function() {
            this.value = this.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
        });
    }

    if (couponForm && couponInput) {
        couponForm.addEventListener("submit", function(e) {
            const val = couponInput.value.trim();
            if (val.length < 3) {
                e.preventDefault();
                alert("Promo code must be at least 3 characters long.");
                couponInput.focus();
            }
        });
    }
});
