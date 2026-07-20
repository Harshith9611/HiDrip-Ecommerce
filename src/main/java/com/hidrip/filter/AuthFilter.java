package com.hidrip.filter;

import java.io.IOException;

import com.hidrip.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*")
public class AuthFilter extends HttpFilter implements Filter {
    private static final java.util.logging.Logger logger = com.hidrip.util.LoggerUtil.getLogger(AuthFilter.class);

    private static final long serialVersionUID = 1L;

    @Override
    public void init(FilterConfig fConfig)
            throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse res =
                (HttpServletResponse) response;

        String contextPath =
                req.getContextPath();

        String path =
                req.getRequestURI()
                   .substring(contextPath.length());

        // =========================================
        // CSRF TOKEN — generate once per session
        // =========================================
        HttpSession session = req.getSession(true);
        if (session.getAttribute("csrfToken") == null) {
            session.setAttribute("csrfToken", java.util.UUID.randomUUID().toString());
        }

        // =========================================
        // CSRF VALIDATION — POST requests only
        // =========================================
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String reqToken = req.getParameter("csrfToken");
            String sessionToken = (String) session.getAttribute("csrfToken");
            logger.info("CSRF Validation - Method: " + req.getMethod() + " | URI: " + req.getRequestURI());
            if (reqToken == null || !reqToken.equals(sessionToken)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF Token");
                return;
            }
        }

        // =========================================
        // PUBLIC PATHS — pass through immediately
        // =========================================
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // =========================================
        // RESOLVE LOGGED-IN USER
        // =========================================
        User user = null;
        if (session != null) {
            user = (User) session.getAttribute("loggedInUser");
        }

        if (user != null) {
            logger.info("Auth filter pass - Path: " + path + " | User: " + user.getEmail() + " | Role: " + user.getRole());
        }

        // =========================================
        // UNAUTHENTICATED — redirect to the right login page
        // =========================================
        if (user == null) {
            if (isAdminPath(path)) {
                // Unauthenticated access to /admin/* → admin login page
                res.sendRedirect(contextPath + "/admin/login");
            } else {
                // Unauthenticated access to any other protected page → customer login
                res.sendRedirect(contextPath + "/login");
            }
            return;
        }

        // =========================================
        // AUTHENTICATED NON-ADMIN on /admin/* path
        // =========================================
        if (isAdminPath(path) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            // Forward to professional access-denied page (not a raw 403 error)
            req.getRequestDispatcher("/WEB-INF/admin/access-denied.jsp")
               .forward(req, res);
            return;
        }

        chain.doFilter(request, response);
    }

    // =========================================
    // PATH HELPERS
    // =========================================

    private boolean isAdminPath(String path) {
        // /admin/login is served by AdminLoginServlet and is already
        // listed as public, so this only catches protected admin pages.
        return path.startsWith("/admin");
    }

    private static final java.util.Set<String> PUBLIC_PATHS = java.util.Set.of(
        "",
        "/",
        "/home",
        "/login",
        "/admin/login",
        "/register",
        "/products",
        "/product-details",
        "/forgot-password",
        "/reset-password"
    );

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.contains(path)
            || path.startsWith("/assets/")
            || path.startsWith("/META-INF/");
    }

    @Override
    public void destroy() {

    }
}
