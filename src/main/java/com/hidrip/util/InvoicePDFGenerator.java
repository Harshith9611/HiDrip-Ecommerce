package com.hidrip.util;

import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.awt.Color;
import java.awt.image.BufferedImage;

import com.hidrip.dao.OrderDAO;
import com.hidrip.dao.UserDAO;
import com.hidrip.dao.impl.OrderDAOImpl;
import com.hidrip.dao.impl.UserDAOImpl;
import com.hidrip.model.Order;
import com.hidrip.model.OrderItem;
import com.hidrip.model.User;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class InvoicePDFGenerator {
    private static final Logger logger = LoggerUtil.getLogger(InvoicePDFGenerator.class);

    public static byte[] generateInvoicePDF(int orderId, String trackingUrl) {
        OrderDAO orderDAO = new OrderDAOImpl();
        UserDAO userDAO = new UserDAOImpl();

        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            logger.warning("[InvoicePDFGenerator] Order not found for ID: " + orderId);
            return null;
        }

        List<OrderItem> items = orderDAO.getOrderItems(orderId);
        User user = userDAO.getUserById(order.getUserId());
        if (user == null) {
            logger.warning("[InvoicePDFGenerator] User not found for ID: " + order.getUserId());
            return null;
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(com.lowagie.text.PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, baos);
            document.open();

            // Fonts configuration
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, new Color(124, 58, 237));
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
            Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(15, 23, 42));
            Font fontRegular = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(71, 85, 105));
            Font fontSmall = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(148, 163, 184));

            // 1. HEADER SECTION
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{60, 40});

            // Logo side
            PdfPCell logoCell = new PdfPCell(new Paragraph("HiDrip", fontTitle));
            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            headerTable.addCell(logoCell);

            // Invoice details side
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy");
            String invoiceDate = sdf.format(order.getOrderDate());
            Paragraph invDetails = new Paragraph();
            invDetails.add(new Phrase("INVOICE\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(79, 70, 229))));
            invDetails.add(new Phrase("Invoice No: INV-" + orderId + "\n", fontBold));
            invDetails.add(new Phrase("Order No: ORD-" + orderId + "\n", fontRegular));
            invDetails.add(new Phrase("Date: " + invoiceDate + "\n", fontRegular));
            invDetails.add(new Phrase("Status: " + order.getOrderStatus() + "\n", fontBold));

            PdfPCell detailsCell = new PdfPCell(invDetails);
            detailsCell.setBorder(Rectangle.NO_BORDER);
            detailsCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            headerTable.addCell(detailsCell);

            document.add(headerTable);
            document.add(new Paragraph("\n"));

            // Divider Line
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lineCell = new PdfPCell();
            lineCell.setFixedHeight(2);
            lineCell.setBackgroundColor(new Color(226, 232, 240));
            lineCell.setBorder(Rectangle.NO_BORDER);
            line.addCell(lineCell);
            document.add(line);
            document.add(new Paragraph("\n"));

            // 2. CUSTOMER & SHIPPING INFO
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{50, 50});

            // Customer/Billing Box
            Paragraph billingInfo = new Paragraph();
            billingInfo.add(new Phrase("Billed To:\n", fontBold));
            billingInfo.add(new Phrase(user.getFullName() + "\n", fontRegular));
            billingInfo.add(new Phrase(user.getEmail() + "\n", fontRegular));
            if (user.getPhone() != null && !user.getPhone().isEmpty()) {
                billingInfo.add(new Phrase("Phone: " + user.getPhone() + "\n", fontRegular));
            }

            PdfPCell billingCell = new PdfPCell(billingInfo);
            billingCell.setBorder(Rectangle.NO_BORDER);
            infoTable.addCell(billingCell);

            // Shipping Box
            Paragraph shippingInfo = new Paragraph();
            shippingInfo.add(new Phrase("Shipped To:\n", fontBold));
            shippingInfo.add(new Phrase(user.getFullName() + "\n", fontRegular));
            shippingInfo.add(new Phrase(order.getDeliveryAddress() + "\n", fontRegular));
            shippingInfo.add(new Phrase("Payment Method: " + order.getPaymentMethod() + "\n", fontRegular));
            shippingInfo.add(new Phrase("Payment Gateway: " + (order.getPaymentGateway() != null ? order.getPaymentGateway() : "COD") + "\n", fontRegular));
            shippingInfo.add(new Phrase("Payment Status: " + (order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING") + "\n", fontRegular));
            if (order.getRazorpayPaymentId() != null && !order.getRazorpayPaymentId().isEmpty()) {
                shippingInfo.add(new Phrase("Transaction ID: " + order.getRazorpayPaymentId() + "\n", fontRegular));
            }

            PdfPCell shippingCell = new PdfPCell(shippingInfo);
            shippingCell.setBorder(Rectangle.NO_BORDER);
            infoTable.addCell(shippingCell);

            document.add(infoTable);
            document.add(new Paragraph("\n\n"));

            // 3. PRODUCT TABLE
            PdfPTable productTable = new PdfPTable(5);
            productTable.setWidthPercentage(100);
            productTable.setWidths(new float[]{40, 20, 15, 10, 15});

            // Headers
            String[] headers = {"Product Item", "Brand", "Unit Price", "Qty", "Total"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, fontHeader));
                cell.setBackgroundColor(new Color(124, 58, 237));
                cell.setPadding(8);
                cell.setBorderColor(new Color(241, 245, 249));
                cell.setHorizontalAlignment(h.equals("Product Item") ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
                productTable.addCell(cell);
            }

            // Data Rows
            for (OrderItem item : items) {
                // Item Name
                String prodName = item.getProduct() != null ? item.getProduct().getProductName() : "Product #" + item.getProductId();
                if (item.getSizeLabel() != null) {
                    prodName += " (Size: " + item.getSizeLabel() + ")";
                }
                PdfPCell nameCell = new PdfPCell(new Paragraph(prodName, fontRegular));
                nameCell.setPadding(8);
                nameCell.setBorderColor(new Color(241, 245, 249));
                productTable.addCell(nameCell);

                // Brand
                String brand = (item.getProduct() != null && item.getProduct().getBrand() != null) ? item.getProduct().getBrand() : "HiDrip";
                PdfPCell brandCell = new PdfPCell(new Paragraph(brand, fontRegular));
                brandCell.setPadding(8);
                brandCell.setBorderColor(new Color(241, 245, 249));
                brandCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                productTable.addCell(brandCell);

                // Unit Price
                PdfPCell upCell = new PdfPCell(new Paragraph("₹" + (int)item.getUnitPrice(), fontRegular));
                upCell.setPadding(8);
                upCell.setBorderColor(new Color(241, 245, 249));
                upCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                productTable.addCell(upCell);

                // Qty
                PdfPCell qtyCell = new PdfPCell(new Paragraph(String.valueOf(item.getQuantity()), fontRegular));
                qtyCell.setPadding(8);
                qtyCell.setBorderColor(new Color(241, 245, 249));
                qtyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                productTable.addCell(qtyCell);

                // Total Price
                PdfPCell totalPriceCell = new PdfPCell(new Paragraph("₹" + (int)item.getTotalPrice(), fontRegular));
                totalPriceCell.setPadding(8);
                totalPriceCell.setBorderColor(new Color(241, 245, 249));
                totalPriceCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                productTable.addCell(totalPriceCell);
            }

            document.add(productTable);
            document.add(new Paragraph("\n"));

            // 4. SUMMARY SECTION (GST 18% included calculation)
            double subtotal = order.getSubtotal();
            double couponDisc = order.getCouponDiscount();
            double delivery = order.getDeliveryFee();
            double finalAmt = order.getFinalAmount();
            double gstVal = (finalAmt * 18.0) / 118.0; // standard 18% included GST

            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(100);
            summaryTable.setWidths(new float[]{70, 30});

            // Empty cell left
            PdfPCell emptyCell = new PdfPCell();
            emptyCell.setBorder(Rectangle.NO_BORDER);
            summaryTable.addCell(emptyCell);

            // Calculations panel right
            PdfPTable calcTable = new PdfPTable(2);
            calcTable.setWidthPercentage(100);

            // Subtotal
            calcTable.addCell(createSummaryLabelCell("Subtotal:", fontRegular));
            calcTable.addCell(createSummaryValCell("₹" + (int)subtotal, fontRegular));

            // Coupon
            if (couponDisc > 0) {
                calcTable.addCell(createSummaryLabelCell("Coupon (" + order.getCouponCode() + "):", fontRegular));
                calcTable.addCell(createSummaryValCell("-₹" + (int)couponDisc, fontRegular));
            }

            // Delivery
            calcTable.addCell(createSummaryLabelCell("Delivery Fee:", fontRegular));
            calcTable.addCell(createSummaryValCell(delivery > 0 ? "₹" + (int)delivery : "FREE", fontRegular));

            // GST
            calcTable.addCell(createSummaryLabelCell("GST (18% Included):", fontRegular));
            calcTable.addCell(createSummaryValCell("₹" + String.format("%.2f", gstVal), fontRegular));

            // Total
            PdfPCell totLbl = createSummaryLabelCell("Grand Total:", fontBold);
            totLbl.setBorderWidthTop(1f);
            totLbl.setBorderColor(new Color(226, 232, 240));
            calcTable.addCell(totLbl);

            PdfPCell totVal = createSummaryValCell("₹" + (int)finalAmt, fontBold);
            totVal.setBorderWidthTop(1f);
            totVal.setBorderColor(new Color(226, 232, 240));
            calcTable.addCell(totVal);

            PdfPCell calcCell = new PdfPCell(calcTable);
            calcCell.setBorder(Rectangle.NO_BORDER);
            summaryTable.addCell(calcCell);

            document.add(summaryTable);
            document.add(new Paragraph("\n"));

            // 5. FOOTER & QR CODE
            PdfPTable footerTable = new PdfPTable(1);
            footerTable.setWidthPercentage(100);

            // QR Code generation
            try {
                BufferedImage qrImg = generateQRCode(trackingUrl);
                Image pdfQr = Image.getInstance(qrImg, null);
                pdfQr.setAlignment(Element.ALIGN_CENTER);
                pdfQr.scalePercent(80);

                PdfPCell qrCell = new PdfPCell(pdfQr);
                qrCell.setBorder(Rectangle.NO_BORDER);
                qrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                qrCell.setPaddingBottom(10);
                footerTable.addCell(qrCell);
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to generate QR Code for tracking URL: " + trackingUrl, e);
            }

            // Terms
            Paragraph termsPara = new Paragraph("Terms & Conditions: Returns are accepted within 7 days of delivery. Keep original tags and invoice intact.", fontSmall);
            termsPara.setAlignment(Element.ALIGN_CENTER);
            PdfPCell termsCell = new PdfPCell(termsPara);
            termsCell.setBorder(Rectangle.NO_BORDER);
            footerTable.addCell(termsCell);

            // Thank You Message
            Paragraph thanksPara = new Paragraph("Thank you for shopping at HiDrip Store! For customer support, reach out to support@hidrip.com", fontRegular);
            thanksPara.setAlignment(Element.ALIGN_CENTER);
            thanksPara.setSpacingBefore(10);
            PdfPCell thanksCell = new PdfPCell(thanksPara);
            thanksCell.setBorder(Rectangle.NO_BORDER);
            footerTable.addCell(thanksCell);

            document.add(footerTable);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Exception occurred during Invoice PDF generation for order ID: " + orderId, e);
        }
        return null;
    }

    private static PdfPCell createSummaryLabelCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setPadding(4);
        return cell;
    }

    private static PdfPCell createSummaryValCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(4);
        return cell;
    }

    private static BufferedImage generateQRCode(String data) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 100, 100);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
}
