package com.hidrip.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.hidrip.util.AdminAnalyticsHelper;
import com.hidrip.util.DBConnection;
import com.hidrip.util.LoggerUtil;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/export")
public class AdminExportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(AdminExportServlet.class);

    private static class ExportOrderRow {
        int orderId;
        String customerName;
        String email;
        double finalAmount;
        String status;
        String orderDate;

        public ExportOrderRow(int orderId, String customerName, String email, double finalAmount, String status, String orderDate) {
            this.orderId = orderId;
            this.customerName = customerName;
            this.email = email;
            this.finalAmount = finalAmount;
            this.status = status;
            this.orderDate = orderDate;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String type = request.getParameter("type");
        if (type == null) type = "csv";
        type = type.trim().toLowerCase();

        String range = request.getParameter("range");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        // 1. Fetch filtered sales orders
        List<ExportOrderRow> rows = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        String filter = AdminAnalyticsHelper.getDateFilterSql(range, startDate, endDate, params);

        String sql = "SELECT o.order_id, u.full_name, u.email, o.final_amount, o.order_status, o.order_date "
                   + "FROM orders o "
                   + "JOIN users u ON o.user_id = u.user_id ";
        if (!filter.isEmpty()) {
            sql += " WHERE " + filter.replace("order_date", "o.order_date");
        }
        sql += " ORDER BY o.order_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ExportOrderRow(
                        rs.getInt("order_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getDouble("final_amount"),
                        rs.getString("order_status"),
                        rs.getTimestamp("order_date").toString()
                    ));
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get export details", e);
        }

        // 2. Export based on type
        if ("pdf".equals(type)) {
            exportPdf(rows, response);
        } else if ("xls".equals(type) || "xlsx".equals(type)) {
            exportExcel(rows, response);
        } else {
            exportCsv(rows, response);
        }
    }

    private void exportCsv(List<ExportOrderRow> rows, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=sales_report.csv");
        
        OutputStream os = response.getOutputStream();
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID,Customer Name,Email,Grand Total,Status,Order Date\n");
        for (ExportOrderRow row : rows) {
            sb.append(row.orderId).append(",")
              .append("\"").append(row.customerName.replace("\"", "\"\"")).append("\",")
              .append("\"").append(row.email.replace("\"", "\"\"")).append("\",")
              .append(row.finalAmount).append(",")
              .append(row.status).append(",")
              .append(row.orderDate).append("\n");
        }
        os.write(sb.toString().getBytes("UTF-8"));
        os.flush();
    }

    private void exportPdf(List<ExportOrderRow> rows, HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=sales_report.pdf");

        try (Document document = new Document()) {
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            Font fontTitle = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("HiDrip Store Sales Report", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            String[] headers = {"Order ID", "Customer", "Email", "Total", "Status", "Date"};
            Font fontHeader = new Font(Font.HELVETICA, 10, Font.BOLD);
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontHeader));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            Font fontBody = new Font(Font.HELVETICA, 9, Font.NORMAL);
            for (ExportOrderRow row : rows) {
                table.addCell(new Phrase("#" + row.orderId, fontBody));
                table.addCell(new Phrase(row.customerName, fontBody));
                table.addCell(new Phrase(row.email, fontBody));
                table.addCell(new Phrase("₹" + row.finalAmount, fontBody));
                table.addCell(new Phrase(row.status, fontBody));
                table.addCell(new Phrase(row.orderDate.substring(0, 16), fontBody));
            }

            document.add(table);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to write sales report PDF", e);
        }
    }

    private void exportExcel(List<ExportOrderRow> rows, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=sales_report.xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Sales Report");
            
            // Header Row
            XSSFRow headerRow = sheet.createRow(0);
            String[] headers = {"Order ID", "Customer Name", "Email", "Grand Total", "Status", "Order Date"};
            for (int i = 0; i < headers.length; i++) {
                XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Data Rows
            int rowIdx = 1;
            for (ExportOrderRow row : rows) {
                XSSFRow sheetRow = sheet.createRow(rowIdx++);
                sheetRow.createCell(0).setCellValue("#" + row.orderId);
                sheetRow.createCell(1).setCellValue(row.customerName);
                sheetRow.createCell(2).setCellValue(row.email);
                sheetRow.createCell(3).setCellValue(row.finalAmount);
                sheetRow.createCell(4).setCellValue(row.status);
                sheetRow.createCell(5).setCellValue(row.orderDate);
            }

            try (OutputStream os = response.getOutputStream()) {
                workbook.write(os);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to write sales report Excel", e);
        }
    }
}
