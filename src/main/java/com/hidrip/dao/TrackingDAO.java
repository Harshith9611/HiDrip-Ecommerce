package com.hidrip.dao;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import com.hidrip.model.TrackingEvent;

public interface TrackingDAO {
    boolean addTrackingEvent(int orderId, String status, String location, String description);
    List<TrackingEvent> getTrackingHistory(int orderId);
    TrackingEvent getLatestEvent(int orderId);
    String generateTrackingNumber(int orderId);
    Date calculateEstimatedDeliveryDate(Timestamp orderDate, String status);
    String assignRandomCourier();
    boolean updateOrderTrackingDetails(int orderId, String trackingNumber, String courierPartner, Date estimatedDeliveryDate);
    boolean updateOrderTrackingDetails(int orderId, String trackingNumber, String courierPartner, Date estimatedDeliveryDate, String warehouse);
}
