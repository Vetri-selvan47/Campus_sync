package com.campussync.util;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * Adds CORS headers so the frontend (served separately during dev)
 * can call the backend API without browser CORS errors.
 * Remove or tighten in production — set allowedOrigin to your domain.
 */
@WebFilter("/*")
public class CorsFilter implements Filter {

    private static final String ALLOWED_ORIGIN = "*"; // Change to specific domain in prod

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req = (HttpServletRequest)  request;
        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader("Access-Control-Allow-Origin",  ALLOWED_ORIGIN);
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        res.setHeader("Access-Control-Max-Age",       "3600");

        // Pre-flight
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        chain.doFilter(request, response);
    }
}
