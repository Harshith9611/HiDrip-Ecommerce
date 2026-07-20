package com.hidrip.dao;

import com.hidrip.model.PasswordResetToken;
import java.sql.Timestamp;

public interface PasswordResetDAO {
    boolean createResetToken(int userId, String token, Timestamp expiryTime);
    PasswordResetToken getResetToken(String token);
    boolean markTokenAsUsed(String token);
    boolean invalidatePreviousTokens(int userId);
    int getRequestCountInLast30Mins(int userId);
}
