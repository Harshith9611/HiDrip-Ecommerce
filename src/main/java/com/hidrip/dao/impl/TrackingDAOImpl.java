package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.hidrip.dao.TrackingDAO;
import com.hidrip.model.TrackingEvent;
import com.hidrip.util.DBConnection;

public class TrackingDAOImpl implements TrackingDAO {

    @Override
    public boolean addTrackingEvent(int orderId, String status, String location, String description) {
        String sql = "INSERT INTO order_tracking (order_id, status, location, description) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setString(2, status);
            ps.setString(3, location);
            ps.setString(4, description);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public List<TrackingEvent> getTrackingHistory(int orderId) {
        List<TrackingEvent> events = new ArrayList<>();
        String sql = "SELECT * FROM order_tracking WHERE order_id = ? ORDER BY updated_at ASC, tracking_id ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TrackingEvent event = new TrackingEvent();
                    event.setTrackingId(rs.getInt("tracking_id"));
                    event.setOrderId(rs.getInt("order_id"));
                    event.setStatus(rs.getString("status"));
                    event.setLocation(rs.getString("location"));
                    event.setDescription(rs.getString("description"));
                    event.setUpdatedAt(rs.getTimestamp("updated_at"));
                    events.add(event);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return events;
    }

    @Override
    public TrackingEvent getLatestEvent(int orderId) {
        String sql = "SELECT * FROM order_tracking WHERE order_id = ? ORDER BY updated_at DESC, tracking_id DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TrackingEvent event = new TrackingEvent();
                    event.setTrackingId(rs.getInt("tracking_id"));
                    event.setOrderId(rs.getInt("order_id"));
                    event.setStatus(rs.getString("status"));
                    event.setLocation(rs.getString("location"));
                    event.setDescription(rs.getString("description"));
                    event.setUpdatedAt(rs.getTimestamp("updated_at"));
                    return event;
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return null;
    }

    @Override
    public String generateTrackingNumber(int orderId) {
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        return "HDR-" + dateStr + "-" + String.format("%06d", orderId);
    }

    @Override
    public Date calculateEstimatedDeliveryDate(Timestamp orderDate, String status) {
        long time = orderDate.getTime();
        long day = 24L * 60L * 60L * 1000L;
        if ("DELIVERED".equalsIgnoreCase(status)) {
            return new Date(System.currentTimeMillis());
        } else if ("SHIPPED".equalsIgnoreCase(status)) {
            return new Date(System.currentTimeMillis() + day); // Tomorrow
        } else if ("PACKED".equalsIgnoreCase(status)) {
            return new Date(time + 3 * day);
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            return null;
        } else {
            return new Date(time + 5 * day); // Placed, Confirmed
        }
    }

    @Override
    public String assignRandomCourier() {
        String[] couriers = {
            "Blue Dart",
            "Delhivery",
            "DTDC",
            "XpressBees",
            "Ekart",
            "Shadowfax",
            "Ecom Express"
        };
        return couriers[new Random().nextInt(couriers.length)];
    }

    @Override
    public boolean updateOrderTrackingDetails(int orderId, String trackingNumber, String courierPartner, Date estimatedDeliveryDate) {
        String sql = "UPDATE orders SET tracking_number = ?, courier_partner = ?, estimated_delivery_date = ? WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trackingNumber);
            ps.setString(2, courierPartner);
            ps.setDate(3, estimatedDeliveryDate);
            ps.setInt(4, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean updateOrderTrackingDetails(int orderId, String trackingNumber, String courierPartner, Date estimatedDeliveryDate, String warehouse) {
        String sql = "UPDATE orders SET tracking_number = ?, courier_partner = ?, estimated_delivery_date = ?, warehouse = ? WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trackingNumber);
            ps.setString(2, courierPartner);
            ps.setDate(3, estimatedDeliveryDate);
            ps.setString(4, warehouse);
            ps.setInt(5, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }
}
