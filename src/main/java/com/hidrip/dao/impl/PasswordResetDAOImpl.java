package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import com.hidrip.dao.PasswordResetDAO;
import com.hidrip.model.PasswordResetToken;
import com.hidrip.util.DBConnection;

public class PasswordResetDAOImpl implements PasswordResetDAO {

    @Override
    public boolean createResetToken(int userId, String token, Timestamp expiryTime) {
        String sql = "INSERT INTO password_resets (user_id, token, expiry_time, used) VALUES (?, ?, ?, 0)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, token);
            ps.setTimestamp(3, expiryTime);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public PasswordResetToken getResetToken(String token) {
        String sql = "SELECT * FROM password_resets WHERE token = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PasswordResetToken t = new PasswordResetToken();
                    t.setResetId(rs.getInt("reset_id"));
                    t.setUserId(rs.getInt("user_id"));
                    t.setToken(rs.getString("token"));
                    t.setExpiryTime(rs.getTimestamp("expiry_time"));
                    t.setUsed(rs.getByte("used") == 1);
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    return t;
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return null;
    }

    @Override
    public boolean markTokenAsUsed(String token) {
        String sql = "UPDATE password_resets SET used = 1 WHERE token = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public boolean invalidatePreviousTokens(int userId) {
        String sql = "UPDATE password_resets SET used = 1 WHERE user_id = ? AND used = 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return false;
    }

    @Override
    public int getRequestCountInLast30Mins(int userId) {
        String sql = "SELECT COUNT(*) FROM password_resets WHERE user_id = ? AND created_at >= DATE_SUB(NOW(), INTERVAL 30 MINUTE)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }
        return 0;
    }
}
