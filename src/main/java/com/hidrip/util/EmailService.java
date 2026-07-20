package com.hidrip.util;

import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import jakarta.activation.DataHandler;
import com.hidrip.model.User;
import com.hidrip.model.Order;

public class EmailService {
    private static final Logger logger = LoggerUtil.getLogger(EmailService.class);
    private static final Properties mailProps = new Properties();

    static {
        try (InputStream input = EmailService.class.getClassLoader().getResourceAsStream("mail.properties")) {
            java.net.URL resource = EmailService.class.getClassLoader().getResource("mail.properties");
            String path = resource != null ? resource.toString() : "Unknown";
            if (input != null) {
                mailProps.load(input);
                logger.info("Successfully loaded mail.properties configuration file from: " + path);
                logger.info("Loaded SMTP Configuration Host: " + mailProps.getProperty("smtp.host") + " | From: " + path);
            } else {
                logger.warning("mail.properties not found in classpath resources. Falling back to default settings.");
                // Set default fallbacks
                mailProps.setProperty("smtp.host", "smtp.gmail.com");
                mailProps.setProperty("smtp.port", "587");
                mailProps.setProperty("smtp.username", "hidripstore@gmail.com");
                mailProps.setProperty("smtp.password", "");
                mailProps.setProperty("smtp.auth", "true");
                mailProps.setProperty("smtp.starttls.enable", "true");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to load mail.properties file", e);
        }
    }

    // Build the premium consistent purple HTML email layout
    private static String buildEmailTemplate(String titleText, String bodyHtml, String buttonText, String buttonUrl, String noticeText) {
        String btnHtml = "";
        if (buttonText != null && !buttonText.isEmpty() && buttonUrl != null && !buttonUrl.isEmpty()) {
            btnHtml = "<div class='btn-container'>"
                    + "  <a href='" + buttonUrl + "' class='reset-btn'>" + buttonText + "</a>"
                    + "</div>";
        }

        String noticeHtml = "";
        if (noticeText != null && !noticeText.isEmpty()) {
            noticeHtml = "<div class='notice'>" + noticeText + "</div>";
        }

        return "<!DOCTYPE html>"
                + "<html>"
                + "<head>"
                + "<meta charset='UTF-8'>"
                + "<style>"
                + "  body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8fafc; color: #1e293b; margin: 0; padding: 0; }"
                + "  .email-container { max-width: 600px; margin: 40px auto; background-color: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05), 0 4px 6px -4px rgba(0, 0, 0, 0.05); border: 1px solid #e2e8f0; }"
                + "  .header { background: linear-gradient(135deg, #7c3aed, #4f46e5); padding: 40px 20px; text-align: center; color: #ffffff; }"
                + "  .header h1 { margin: 0; font-size: 28px; font-weight: 700; letter-spacing: -0.5px; }"
                + "  .content { padding: 40px 30px; line-height: 1.6; }"
                + "  .content h2 { color: #0f172a; font-size: 20px; font-weight: 600; margin-top: 0; margin-bottom: 20px; }"
                + "  .content p { font-size: 15px; color: #475569; margin-bottom: 30px; }"
                + "  .btn-container { text-align: center; margin-bottom: 30px; }"
                + "  .reset-btn { display: inline-block; padding: 14px 30px; background: linear-gradient(135deg, #7c3aed, #4f46e5); color: #ffffff !important; text-decoration: none; border-radius: 12px; font-size: 15px; font-weight: 600; box-shadow: 0 4px 6px -1px rgba(124, 58, 237, 0.3); transition: all 0.2s; }"
                + "  .notice { font-size: 13px; color: #94a3b8; background-color: #f1f5f9; padding: 15px; border-radius: 8px; border-left: 4px solid #7c3aed; margin-bottom: 20px; }"
                + "  .footer { padding: 25px; background-color: #f8fafc; text-align: center; border-top: 1px solid #e2e8f0; font-size: 12px; color: #64748b; }"
                + "  .footer a { color: #7c3aed; text-decoration: none; font-weight: 500; }"
                + "</style>"
                + "</head>"
                + "<body>"
                + "  <div class='email-container'>"
                + "    <div class='header'>"
                + "      <h1>HiDrip</h1>"
                + "    </div>"
                + "    <div class='content'>"
                + "      <h2>" + titleText + "</h2>"
                + "      " + bodyHtml
                + "      " + btnHtml
                + "      " + noticeHtml
                + "    </div>"
                + "    <div class='footer'>"
                + "      &copy; 2026 HiDrip Fashion E-Commerce. All rights reserved.<br>"
                + "      Need support? Contact us at <a href='mailto:support@hidrip.com'>support@hidrip.com</a>"
                + "    </div>"
                + "  </div>"
                + "</body>"
                + "</html>";
    }

    public static boolean sendBrandedEmail(String recipientEmail, String subject, String titleText, String bodyHtml, String buttonText, String buttonUrl, String noticeText, byte[] attachmentBytes, String attachmentFilename) throws Exception {
        String host = mailProps.getProperty("smtp.host");
        String port = mailProps.getProperty("smtp.port");
        final String username = mailProps.getProperty("smtp.username");
        final String password = mailProps.getProperty("smtp.password");
        String auth = mailProps.getProperty("smtp.auth");
        String starttls = mailProps.getProperty("smtp.starttls.enable");

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        props.put("mail.smtp.auth", auth);
        props.put("mail.smtp.starttls.enable", starttls);
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");

        Session session;
        if ("true".equalsIgnoreCase(auth)) {
            session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
        } else {
            session = Session.getInstance(props);
        }

        session.setDebug(true);

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username, "HiDrip Store"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);

            String htmlContent = buildEmailTemplate(titleText, bodyHtml, buttonText, buttonUrl, noticeText);

            MimeMultipart multipart = new MimeMultipart();

            // Text / HTML Part
            MimeBodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(htmlContent, "text/html; charset=UTF-8");
            multipart.addBodyPart(messageBodyPart);

            // Attachment Part
            if (attachmentBytes != null && attachmentBytes.length > 0) {
                MimeBodyPart attachPart = new MimeBodyPart();
                ByteArrayDataSource source = new ByteArrayDataSource(attachmentBytes, "application/pdf");
                attachPart.setDataHandler(new DataHandler(source));
                attachPart.setFileName(attachmentFilename);
                multipart.addBodyPart(attachPart);
            }

            message.setContent(multipart);

            Transport transport = session.getTransport("smtp");
            transport.connect(host, Integer.parseInt(port), username, password);
            transport.sendMessage(message, message.getAllRecipients());
            transport.close();

            logger.info("Successfully sent email (" + subject + ") to " + recipientEmail);
            return true;
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Exception occurred while sending email (" + subject + ") to " + recipientEmail, e);
            throw e;
        }
    }

    public static boolean sendResetEmail(String recipientEmail, String customerName, String resetUrl) throws Exception {
        String body = "<p>We received a request to reset the password associated with your account. Click the button below to choose a new password and regain access to your premium fashion store profile.</p>";
        String notice = "<strong>Security Notice:</strong> This password reset link is valid for <strong>30 minutes</strong>. If you did not initiate this request, you can safely ignore this email; your password will remain secure.";
        return sendBrandedEmail(recipientEmail, "HiDrip Password Reset Request", "Hello, " + customerName + "!", body, "Reset Password", resetUrl, notice, null, null);
    }

    public static boolean sendWelcomeEmail(String recipientEmail, String customerName) throws Exception {
        String body = "<p>Welcome to HiDrip Store, your destination for premium fashion and streetwear. We are excited to have you join our community.</p><p>Browse our latest arrivals and explore your premium profile dashboard today.</p>";
        return sendBrandedEmail(recipientEmail, "Welcome to HiDrip Store", "Welcome, " + customerName + "!", body, "Explore Collection", "http://localhost:8080/HiDrip/", null, null, null);
    }

    public static boolean sendWelcomeEmail(User user) throws Exception {
        String body = "<p>Welcome to HiDrip Store, your destination for premium fashion and streetwear. We are excited to have you join our community.</p>"
                    + "<p><strong>Registered Email:</strong> " + user.getEmail() + "</p>"
                    + "<p>Browse our latest arrivals and explore your premium profile dashboard today.</p>";
        return sendBrandedEmail(user.getEmail(), 
                                "Welcome to HiDrip – Your Fashion Journey Starts Here!", 
                                "Welcome, " + user.getFullName() + "!", 
                                body, 
                                "Start Shopping", 
                                "http://localhost:8080/HiDrip/home", 
                                null, 
                                null, 
                                null);
    }

    public static boolean sendAdminRegistrationNotification(User user) throws Exception {
        String timestampStr = user.getCreatedAt() != null 
            ? new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(user.getCreatedAt())
            : new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String body = "<p>A new customer has registered on the platform:</p>"
                    + "<div style='background-color:#f1f5f9; padding:15px; border-radius:8px; font-family:monospace; margin-bottom:20px; border-left:4px solid #4f46e5;'>"
                    + "  <strong>Name:</strong> " + user.getFullName() + "<br/>"
                    + "  <strong>Email:</strong> " + user.getEmail() + "<br/>"
                    + "  <strong>Registered At:</strong> " + timestampStr + ""
                    + "</div>";
        return sendBrandedEmail("hidripadmin@gmail.com", 
                                "New Customer Registration", 
                                "New Account Created", 
                                body, 
                                null, 
                                null, 
                                null, 
                                null, 
                                null);
    }

    public static boolean sendOrderConfirmation(String recipientEmail, String customerName, int orderId, byte[] invoicePdf) throws Exception {
        String paymentDetailsHtml = "";
        try {
            com.hidrip.dao.OrderDAO orderDAO = new com.hidrip.dao.impl.OrderDAOImpl();
            Order order = orderDAO.getOrderById(orderId);
            if (order != null) {
                paymentDetailsHtml = "<p><strong>Payment Confirmation Details:</strong><br/>"
                                   + "• Method: " + order.getPaymentMethod() + "<br/>"
                                   + "• Gateway: " + (order.getPaymentGateway() != null ? order.getPaymentGateway() : "COD") + "<br/>"
                                   + "• Status: " + (order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING") + "</p>";
                if (order.getRazorpayPaymentId() != null && !order.getRazorpayPaymentId().isEmpty()) {
                    paymentDetailsHtml += "<p>• Transaction ID: " + order.getRazorpayPaymentId() + "</p>";
                }
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to retrieve order details for confirmation email", e);
        }

        String body = "<p>Thank you for your order! We are currently processing your order <strong>ORD-" + orderId + "</strong>.</p>"
                    + paymentDetailsHtml
                    + "<p>A detailed invoice has been attached to this email. You can also view your real-time tracking information from your order history panel.</p>";
        return sendBrandedEmail(recipientEmail, "HiDrip Order Confirmation - ORD-" + orderId, "Order Placed Successfully!", body, "Track Order", "http://localhost:8080/HiDrip/track-order?id=" + orderId, null, invoicePdf, "invoice_" + orderId + ".pdf");
    }

    public static boolean sendPaymentSuccessful(String recipientEmail, String customerName, int orderId) throws Exception {
        String body = "<p>We have successfully processed payment for order <strong>ORD-" + orderId + "</strong>.</p>"
                    + "<p>Your order is now being packed and prepared for dispatch from our warehouse.</p>";
        return sendBrandedEmail(recipientEmail, "HiDrip Payment Successful - ORD-" + orderId, "Payment Received!", body, null, null, null, null, null);
    }

    public static boolean sendPackedEmail(String recipientEmail, String customerName, int orderId) throws Exception {
        String body = "<p>Great news! Your order <strong>ORD-" + orderId + "</strong> has been packed and is ready for courier handoff.</p>";
        return sendBrandedEmail(recipientEmail, "HiDrip Order Packed - ORD-" + orderId, "Packed & Ready!", body, null, null, null, null, null);
    }

    public static boolean sendShippedEmail(String recipientEmail, String customerName, int orderId) throws Exception {
        String body = "<p>Your order <strong>ORD-" + orderId + "</strong> has been handed over to the courier and is on its way!</p>";
        return sendBrandedEmail(recipientEmail, "HiDrip Order Shipped - ORD-" + orderId, "On Its Way!", body, "Track Order", "http://localhost:8080/HiDrip/track-order?id=" + orderId, null, null, null);
    }

    public static boolean sendOutForDeliveryEmail(String recipientEmail, String customerName, int orderId) throws Exception {
        String body = "<p>Your package for order <strong>ORD-" + orderId + "</strong> is out for delivery today. Please make sure someone is available to receive it.</p>";
        return sendBrandedEmail(recipientEmail, "HiDrip Package Out for Delivery - ORD-" + orderId, "Out for Delivery Today!", body, null, null, null, null, null);
    }

    public static boolean sendDeliveredEmail(String recipientEmail, String customerName, int orderId) throws Exception {
        String body = "<p>Your order <strong>ORD-" + orderId + "</strong> has been delivered successfully. We hope you love your new outfit!</p>";
        return sendBrandedEmail(recipientEmail, "HiDrip Order Delivered - ORD-" + orderId, "Delivered!", body, "Write Review", "http://localhost:8080/HiDrip/order-details?id=" + orderId, null, null, null);
    }
}
