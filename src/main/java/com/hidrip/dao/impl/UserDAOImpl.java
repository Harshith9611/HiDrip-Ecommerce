package com.hidrip.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.hidrip.dao.UserDAO;
import com.hidrip.model.User;
import com.hidrip.util.DBConnection;

public class UserDAOImpl implements UserDAO {
    private static final java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(UserDAOImpl.class);



    // =========================
    // REGISTER USER
    // =========================

    @Override
    public boolean registerUser(User user) {

        boolean status = false;

        String sql =
        "INSERT INTO users(full_name,email,phone,password,gender,address,role) "
      + "VALUES (?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());

            ps.setString(2, user.getEmail());

            ps.setString(3, user.getPhone());

            String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(user.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt());
            ps.setString(4, hashedPassword);

            ps.setString(5, user.getGender());

            ps.setString(6, user.getAddress());

            ps.setString(7, "CUSTOMER");

            status = ps.executeUpdate() > 0;

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return status;
    }



    // =========================
    // LOGIN USER
    // =========================

    @Override
    public User loginUser(String email,
                          String password) {

        User user = null;

        String sql =
        "SELECT * FROM users WHERE email=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs =
                    ps.executeQuery();

            if(rs.next()) {
                String dbPassword = rs.getString("password");
                boolean passwordMatch = false;
                
                if (dbPassword != null && (dbPassword.startsWith("$2a$") || dbPassword.startsWith("$2b$") || dbPassword.startsWith("$2y$"))) {
                    passwordMatch = org.mindrot.jbcrypt.BCrypt.checkpw(password, dbPassword);
                } else {
                    if (password.equals(dbPassword)) {
                        passwordMatch = true;
                        String newHash = org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());
                        updatePassword(rs.getInt("user_id"), newHash);
                    }
                }

                if (passwordMatch) {
                    user = extractUser(rs);
                }
            }

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return user;
    }



    // =========================
    // GET USER BY ID
    // =========================

    @Override
    public User getUserById(int userId) {

        User user = null;

        String sql =
        "SELECT * FROM users WHERE user_id=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs =
                    ps.executeQuery();

            if(rs.next()) {

                user = extractUser(rs);
            }

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return user;
    }



    // =========================
    // GET USER BY EMAIL
    // =========================

    @Override
    public User getUserByEmail(String email) {

        User user = null;

        String sql =
        "SELECT * FROM users WHERE email=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs =
                    ps.executeQuery();

            if(rs.next()) {

                user = extractUser(rs);
            }

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return user;
    }



    // =========================
    // GET USER BY PHONE
    // =========================

    @Override
    public User getUserByPhone(String phone) {

        User user = null;

        String sql =
        "SELECT * FROM users WHERE phone=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1, phone);

            ResultSet rs =
                    ps.executeQuery();

            if(rs.next()) {

                user = extractUser(rs);
            }

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return user;
    }

   



 /* =========================================
    DELETE USER
 ========================================= */

    @Override
    public boolean deleteUser(int userId) {
        boolean deleted = false;
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // DELETE REVIEWS
            try (PreparedStatement psReviews = con.prepareStatement("DELETE FROM product_reviews WHERE user_id=?")) {
                psReviews.setInt(1, userId);
                psReviews.executeUpdate();
            }

            // DELETE WISHLIST
            try (PreparedStatement psWishlist = con.prepareStatement("DELETE FROM wishlist WHERE user_id=?")) {
                psWishlist.setInt(1, userId);
                psWishlist.executeUpdate();
            }

            // DELETE CART ITEMS
            try (PreparedStatement psCartItems = con.prepareStatement("DELETE FROM cart_items WHERE cart_id IN (SELECT cart_id FROM cart WHERE user_id=?)")) {
                psCartItems.setInt(1, userId);
                psCartItems.executeUpdate();
            }

            // DELETE CART
            try (PreparedStatement psCart = con.prepareStatement("DELETE FROM cart WHERE user_id=?")) {
                psCart.setInt(1, userId);
                psCart.executeUpdate();
            }

            // DELETE ORDER ITEMS
            try (PreparedStatement psOrderItems = con.prepareStatement("DELETE FROM order_items WHERE order_id IN (SELECT order_id FROM orders WHERE user_id=?)")) {
                psOrderItems.setInt(1, userId);
                psOrderItems.executeUpdate();
            }

            // DELETE ORDERS
            try (PreparedStatement psOrders = con.prepareStatement("DELETE FROM orders WHERE user_id=?")) {
                psOrders.setInt(1, userId);
                psOrders.executeUpdate();
            }

            // DELETE USER
            try (PreparedStatement psUser = con.prepareStatement("DELETE FROM users WHERE user_id=?")) {
                psUser.setInt(1, userId);
                deleted = psUser.executeUpdate() > 0;
            }

            if (deleted) {
                con.commit();
            } else {
                con.rollback();
            }
            logger.info("USER DELETED: " + deleted);

        } catch (Exception e) {
            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
            if (con != null) {
                try { con.rollback(); } catch (Exception ignored) {}
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {}
            }
        }
        return deleted;
    }

 /* =========================================
    UPDATE USER ROLE
 ========================================= */

 @Override
 public boolean updateUserRole(
         int userId,
         String role) {

     boolean updated = false;



     String sql =
     "UPDATE users "
     + "SET role=? "
     + "WHERE user_id=?";



     try(Connection con =
             DBConnection.getConnection();

         PreparedStatement ps =
         con.prepareStatement(sql)) {

         ps.setString(1,
                 role);

         ps.setInt(2,
                 userId);



         updated =
         ps.executeUpdate() > 0;
     }

     catch(Exception e) {

         java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
     }

     return updated;
 }


    // =========================
    // UPDATE USER
    // =========================

    @Override
    public boolean updateUser(User user) {

        boolean status = false;

        String sql =
        "UPDATE users "
      + "SET full_name=?, phone=?, "
      + "gender=?, address=?, profile_image=? "
      + "WHERE user_id=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1,
                    user.getFullName());

            ps.setString(2,
                    user.getPhone());

            ps.setString(3,
                    user.getGender());

            ps.setString(4,
                    user.getAddress());

            ps.setString(5,
                    user.getProfileImage());

            ps.setInt(6,
                    user.getUserId());

            status =
            ps.executeUpdate() > 0;

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return status;
    }



    // =========================
    // UPDATE PASSWORD
    // =========================

    @Override
    public boolean updatePassword(int userId,
                                  String newPassword) {

        boolean status = false;

        String sql =
        "UPDATE users "
      + "SET password=? "
      + "WHERE user_id=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1,
                    newPassword);

            ps.setInt(2,
                    userId);

            status =
            ps.executeUpdate() > 0;

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return status;
    }



    // =========================
    // EMAIL EXISTS
    // =========================

    @Override
    public boolean emailExists(String email) {

        boolean exists = false;

        String sql =
        "SELECT user_id "
      + "FROM users WHERE email=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs =
                    ps.executeQuery();

            exists = rs.next();

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return exists;
    }



    // =========================
    // PHONE EXISTS
    // =========================

    @Override
    public boolean phoneExists(String phone) {

        boolean exists = false;

        String sql =
        "SELECT user_id "
      + "FROM users WHERE phone=?";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql)) {

            ps.setString(1, phone);

            ResultSet rs =
                    ps.executeQuery();

            exists = rs.next();

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return exists;
    }



    // =========================
    // GET ALL USERS
    // =========================

    @Override
    public List<User> getAllUsers() {

        List<User> users =
                new ArrayList<>();

        String sql =
        "SELECT * FROM users";

        try (Connection con =
             DBConnection.getConnection();

             PreparedStatement ps =
             con.prepareStatement(sql);

             ResultSet rs =
             ps.executeQuery()) {

            while(rs.next()) {

                users.add(
                        extractUser(rs));
            }

        } catch (Exception e) {

            java.util.logging.Logger.getGlobal().log(java.util.logging.Level.SEVERE, "Exception occurred", e);
        }

        return users;
    }



    // =========================
    // COMMON RESULTSET MAPPER
    // =========================

    private User extractUser(ResultSet rs)
            throws Exception {

        User user = new User();

        user.setUserId(
                rs.getInt("user_id"));

        user.setFullName(
                rs.getString("full_name"));

        user.setEmail(
                rs.getString("email"));

        user.setPhone(
                rs.getString("phone"));

        user.setPassword(
                rs.getString("password"));

        user.setGender(
                rs.getString("gender"));

        user.setAddress(
                rs.getString("address"));

        user.setRole(
                rs.getString("role"));

        user.setCreatedAt(
                rs.getTimestamp("created_at"));

        user.setProfileImage(
                rs.getString("profile_image"));

        return user;
    }

}
