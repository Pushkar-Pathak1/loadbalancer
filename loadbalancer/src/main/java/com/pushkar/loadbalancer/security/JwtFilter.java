package com.pushkar.loadbalancer.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter implements Filter {

    private final JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;

        // allow public endpoints
        if (request.getRequestURI().startsWith("/auth")
                || request.getRequestURI().startsWith("/monitor")) {

            chain.doFilter(req, res);
            return;
        }

        String token = request.getHeader("Authorization");

        if (token == null || !token.startsWith("Bearer ")) {
            throw new ServletException("Missing token");
        }

        token = token.substring(7);

        String user = jwtUtil.validateToken(token);

        if (user == null) {
            throw new ServletException("Invalid token");
        }

        request.setAttribute("user", user);

        chain.doFilter(req, res);
    }
}
