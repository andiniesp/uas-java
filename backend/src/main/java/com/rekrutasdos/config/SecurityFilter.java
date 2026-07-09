package com.rekrutasdos.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(2)
public class SecurityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String path = req.getRequestURI();

        if (path.startsWith("/api/auth/") || path.equals("/api/auth")) {
            chain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/api/")) {
            String userId = req.getHeader("X-User-Id");
            String userRole = req.getHeader("X-User-Role");

            if (userId == null || userId.isBlank() || userRole == null || userRole.isBlank()) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.setContentType("application/json");
                res.getWriter().write("{\"message\":\"Unauthorized: missing X-User-Id or X-User-Role header\"}");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
