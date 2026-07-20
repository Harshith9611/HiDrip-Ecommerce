package com.hidrip.controller;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import com.hidrip.dao.UserDAO;
import com.hidrip.dao.impl.UserDAOImpl;
import com.hidrip.model.User;
import com.hidrip.util.LoggerUtil;
import com.hidrip.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/profile")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1,  // 1 MB
    maxFileSize = 1024 * 1024 * 5,       // 5 MB max
    maxRequestSize = 1024 * 1024 * 10    // 10 MB max
)
public class ProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerUtil.getLogger(ProfileServlet.class);

    // =========================================
    // LOAD PROFILE PAGE
    // =========================================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");
        request.setAttribute("user", user);

        request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
    }

    // =========================================
    // UPDATE PROFILE
    // =========================================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("loggedInUser");

        // =========================================
        // FORM DATA
        // =========================================
        String fullName = ValidationUtil.sanitize(request.getParameter("fullName"));
        String phone = ValidationUtil.sanitize(request.getParameter("phone"));
        String address = ValidationUtil.sanitize(request.getParameter("address"));

        User formUser = new User();
        formUser.setUserId(currentUser.getUserId());
        formUser.setEmail(currentUser.getEmail());
        formUser.setFullName(fullName != null ? fullName : "");
        formUser.setPhone(phone != null ? phone : "");
        formUser.setAddress(address != null ? address : "");
        formUser.setGender(currentUser.getGender());
        formUser.setRole(currentUser.getRole());
        formUser.setProfileImage(currentUser.getProfileImage());

        if (!ValidationUtil.isValidLength(fullName, 2, 100)) {
            request.setAttribute("errorMessage", "Full name must be between 2 and 100 characters");
            request.setAttribute("user", formUser);
            request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
            return;
        }

        if (ValidationUtil.isEmpty(phone) || ValidationUtil.isEmpty(address)) {
            request.setAttribute("errorMessage", "Phone and address are required");
            request.setAttribute("user", formUser);
            request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
            return;
        }

        // =========================================
        // FILE UPLOAD & SAFETY CHECKS
        // =========================================
        Part filePart = null;
        try {
            filePart = request.getPart("profileImageFile");
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error parsing file upload parts", e);
        }

        String newAvatarPath = null;

        if (filePart != null && filePart.getSize() > 0) {
            // Validate Max Size (5 MB)
            if (filePart.getSize() > 1024 * 1024 * 5) {
                request.setAttribute("errorMessage", "Profile image size exceeds 5MB limit.");
                request.setAttribute("user", formUser);
                request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                return;
            }

            // Validate MIME type
            String contentType = filePart.getContentType();
            if (contentType == null || (!contentType.equals("image/png") && !contentType.equals("image/jpeg") && !contentType.equals("image/jpg"))) {
                request.setAttribute("errorMessage", "Only PNG, JPG, and JPEG formats are supported.");
                request.setAttribute("user", formUser);
                request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                return;
            }

            // Read, Resize to 150x150, and Convert to PNG
            try {
                BufferedImage originalImg = ImageIO.read(filePart.getInputStream());
                if (originalImg != null) {
                    BufferedImage resizedImg = resizeImage(originalImg, 150, 150);

                    // Setup Destination File Path using UUID to avoid conflict
                    String uploadsDirName = "uploads" + File.separator + "avatars";
                    String uploadPath = request.getServletContext().getRealPath("/") + uploadsDirName;
                    File uploadDir = new File(uploadPath);
                    if (!uploadDir.exists()) {
                        uploadDir.mkdirs();
                    }

                    String uuidFilename = UUID.randomUUID().toString() + ".png";
                    File destFile = new File(uploadDir, uuidFilename);
                    ImageIO.write(resizedImg, "png", destFile);

                    newAvatarPath = "uploads/avatars/" + uuidFilename;

                    // Delete previous avatar file if exists
                    if (currentUser.getProfileImage() != null && !currentUser.getProfileImage().isEmpty()) {
                        String oldRealPath = request.getServletContext().getRealPath("/") + currentUser.getProfileImage();
                        File oldFile = new File(oldRealPath);
                        if (oldFile.exists() && oldFile.isFile()) {
                            oldFile.delete();
                            logger.info("[ProfileServlet] Deleted old avatar file: " + oldRealPath);
                        }
                    }

                    logger.info("[ProfileServlet] Successfully uploaded and scaled new avatar: " + newAvatarPath);
                } else {
                    request.setAttribute("errorMessage", "Uploaded file is not a valid image.");
                    request.setAttribute("user", formUser);
                    request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                    return;
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Failed to parse and save profile image upload", e);
                request.setAttribute("errorMessage", "Image upload failed. Please try again.");
                request.setAttribute("user", formUser);
                request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                return;
            }
        }

        // =========================================
        // UPDATE USER OBJECT
        // =========================================
        currentUser.setFullName(fullName);
        currentUser.setPhone(phone);
        currentUser.setAddress(address);
        if (newAvatarPath != null) {
            currentUser.setProfileImage(newAvatarPath);
        }

        // =========================================
        // UPDATE DB
        // =========================================
        UserDAO userDAO = new UserDAOImpl();
        boolean success = userDAO.updateUser(currentUser);

        // =========================================
        // SUCCESS OR FAILURE
        // =========================================
        if (success) {
            logger.info("Profile updated successfully for user: " + currentUser.getEmail());
            session.setAttribute("loggedInUser", currentUser);
            request.setAttribute("successMessage", "Profile Updated Successfully");
        } else {
            logger.warning("Profile update failed in database for user: " + currentUser.getEmail());
            request.setAttribute("errorMessage", "Profile Update Failed");
        }

        request.setAttribute("user", currentUser);
        request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
    }

    private BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = resizedImage.createGraphics();
        
        // Use high-quality rendering hints
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        g2d.dispose();
        
        return resizedImage;
    }
}
