package com.pushkar.loadbalancer.logging;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {

        HttpServletRequest request = (HttpServletRequest) req;

        long start = System.currentTimeMillis();

        String method = request.getMethod();
        String path = request.getRequestURI();

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null) ip = request.getRemoteAddr();

        Object user = request.getAttribute("user");

        try {

            // 🔹 Proceed request
            chain.doFilter(req, res);

        } catch (Exception e) {

            // 🔴 ERROR LOG (structured)
            log.error(
                "{{\"event\":\"error\",\"time\":\"{}\",\"method\":\"{}\",\"path\":\"{}\",\"user\":\"{}\",\"error\":\"{}\"}}",
                Instant.now(),
                method,
                path,
                user != null ? user : "anonymous",
                e.getMessage()
            );

            throw new RuntimeException(e);

        } finally {

            long duration = System.currentTimeMillis() - start;

            // 🟢 REQUEST LOG (structured)
            log.info(
                "{{\"event\":\"request\",\"time\":\"{}\",\"method\":\"{}\",\"path\":\"{}\",\"ip\":\"{}\",\"user\":\"{}\",\"latency_ms\":{}}}",
                Instant.now(),
                method,
                path,
                ip,
                user != null ? user : "anonymous",
                duration
            );

            // 🔵 RESPONSE LOG (structured)
            log.info(
                "{{\"event\":\"response\",\"path\":\"{}\",\"user\":\"{}\",\"latency_ms\":{}}}",
                path,
                user != null ? user : "anonymous",
                duration
            );
        }
    }
}