package com.hidrip.filter;

import java.io.IOException;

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

/**
 * Phase 7.2 Security Headers Filter
 * Applies OWASP-recommended HTTP security headers on every response.
 */
@WebFilter("/*")
public class SecurityHeadersFilter extends HttpFilter implements Filter {

    private static final long serialVersionUID = 1L;

    @Override
    public void init(FilterConfig fConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req = (HttpServletRequest)  request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Prevent MIME-type sniffing
        res.setHeader("X-Content-Type-Options", "nosniff");

        // Prevent clickjacking
        res.setHeader("X-Frame-Options", "DENY");

        // XSS protection (legacy browsers)
        res.setHeader("X-XSS-Protection", "1; mode=block");

        // Referrer policy — don't leak URL to third parties
        res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        // Disable browser features not needed by this app
        res.setHeader("Permissions-Policy",
            "camera=(), microphone=(), geolocation=(), payment=()");

        // Basic Content-Security-Policy — allows inline styles/scripts needed by app
        // Tightened to same-origin; CDNs are explicitly allowlisted
        res.setHeader("Content-Security-Policy",
            "default-src 'self'; " +
            "script-src 'self' 'unsafe-inline' https://checkout.razorpay.com https://cdnjs.cloudflare.com https://kit.fontawesome.com https://cdn.jsdelivr.net; " +
            "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://cdnjs.cloudflare.com https://ka-f.fontawesome.com; " +
            "font-src 'self' https://fonts.gstatic.com https://ka-f.fontawesome.com https://cdnjs.cloudflare.com; " +
            "img-src 'self' data: https: blob:; " +
            "connect-src 'self' https://checkout.razorpay.com https://lumberjack.razorpay.com; " +
            "frame-src https://api.razorpay.com https://checkout.razorpay.com; " +
            "object-src 'none'; " +
            "base-uri 'self'; " +
            "form-action 'self'");

        // Prevent caching of authenticated responses, but cache static assets
        String path = req.getRequestURI().substring(req.getContextPath().length());
        boolean isStaticAsset = path.startsWith("/assets/");
        if (!isStaticAsset) {
            res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
            res.setHeader("Pragma", "no-cache");
        } else {
            // Cache static assets for 1 year (31536000 seconds)
            res.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
