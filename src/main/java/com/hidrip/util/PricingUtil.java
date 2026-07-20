package com.hidrip.util;

public class PricingUtil {
    public static double calculateDeliveryFee(double subtotal) {
        return subtotal >= 500.0 ? 0.0 : 40.0;
    }

    public static double calculateFinalAmount(double subtotal, double deliveryFee, double discount) {
        double result = subtotal + deliveryFee - discount;
        return result < 0.0 ? 0.0 : result;
    }
}
