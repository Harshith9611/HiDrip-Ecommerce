package com.hidrip.util;

import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

public class PaymentService {
    private static final Logger logger = LoggerUtil.getLogger(PaymentService.class);
    
    private static String keyId = null;
    private static String keySecret = null;

    static {
        Properties props = new Properties();
        try (InputStream input = PaymentService.class.getClassLoader().getResourceAsStream("payment.properties")) {
            if (input != null) {
                props.load(input);
                keyId = props.getProperty("razorpay.key_id");
                keySecret = props.getProperty("razorpay.key_secret");
            } else {
                logger.severe("payment.properties not found in classpath!");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to load payment.properties", e);
        }
        logger.info("Key Loaded: " + (keyId != null && !keyId.trim().isEmpty()));
        logger.info("Secret Loaded: " + (keySecret != null && !keySecret.trim().isEmpty()));
    }

    private static RazorpayClient getClient() {
        if (keyId == null || keySecret == null) {
            logger.severe("Razorpay credentials are null. Cannot initialize client.");
            throw new IllegalStateException("Razorpay credentials are null");
        }
        try {
            return new RazorpayClient(keyId, keySecret);
        } catch (RazorpayException e) {
            logger.log(Level.SEVERE, "Failed to initialize Razorpay Client", e);
            throw new RuntimeException("Failed to initialize Razorpay Client", e);
        }
    }

    public static String getRazorpayKeyId() {
        return keyId;
    }

    public static String createRazorpayOrder(double amount) {
        logger.info("Razorpay Key ID loaded? " + (keyId != null));
        logger.info("Razorpay Secret loaded? " + (keySecret != null));
        logger.info("Amount received: " + amount);
        long amountInPaise = Math.round(amount * 100.0);
        logger.info("Amount converted to paise: " + amountInPaise);
        logger.info("Currency: INR");
        String receiptId = "txn_" + System.currentTimeMillis();
        logger.info("Receipt ID: " + receiptId);

        RazorpayClient client = getClient();
        if (client == null) {
            logger.severe("Razorpay client is null. Cannot create order.");
            return null;
        }
        try {
            org.json.JSONObject orderRequest = new org.json.JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", receiptId);
            
            logger.info("Calling Razorpay API...");
            com.razorpay.Order order = client.orders.create(orderRequest);
            return order.get("id").toString();
        } catch (RazorpayException e) {
            logger.severe("RazorpayException message: " + e.getMessage());
            logger.log(Level.SEVERE, "Exception while creating Razorpay Order", e);
            throw new RuntimeException("Razorpay exception during order creation: " + e.getMessage(), e);
        }
    }

    public static boolean verifySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        try {
            org.json.JSONObject attributes = new org.json.JSONObject();
            attributes.put("razorpay_order_id", razorpayOrderId);
            attributes.put("razorpay_payment_id", razorpayPaymentId);
            attributes.put("razorpay_signature", razorpaySignature);
            
            return Utils.verifyPaymentSignature(attributes, keySecret);
        } catch (RazorpayException e) {
            logger.log(Level.SEVERE, "Razorpay signature verification exception", e);
            return false;
        }
    }
}
