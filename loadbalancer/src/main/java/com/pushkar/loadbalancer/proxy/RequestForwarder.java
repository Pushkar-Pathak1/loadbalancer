package com.pushkar.loadbalancer.proxy;

import com.pushkar.loadbalancer.backend.BackendServer;
import com.pushkar.loadbalancer.balancer.StrategyManager;
import com.pushkar.loadbalancer.cache.RequestCache;
import com.pushkar.loadbalancer.proxy.ResponseCache;
import com.pushkar.loadbalancer.ratelimiter.TokenBucketRateLimiter;
import com.pushkar.loadbalancer.ratelimiter.SlidingWindowRateLimiter;
import com.pushkar.loadbalancer.ratelimiter.UserRateLimiter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestForwarder {

    private final StrategyManager strategyManager;
    private final TokenBucketRateLimiter rateLimiter;
    private final SlidingWindowRateLimiter slidingWindowRateLimiter;
    private final UserRateLimiter userRateLimiter;
    private final RequestCache requestCache;
    private final ResponseCache responseCache;

    private final RestTemplate restTemplate = createRestTemplate();

    private RestTemplate createRestTemplate() {
        var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(2000);
        return new RestTemplate(factory);
    }

    // ------------------------------
    // CIRCUIT BREAKER
    // ------------------------------
    private boolean circuitOpen = false;
    private long circuitOpenTime = 0;
    private final long BREAKER_TIMEOUT = 5000;

    private boolean isCircuitOpen() {
        if (!circuitOpen) return false;

        long elapsed = System.currentTimeMillis() - circuitOpenTime;

        if (elapsed > BREAKER_TIMEOUT) {
            circuitOpen = false;
            log.info("{\"event\":\"circuit_closed\"}");
            return false;
        }
        return true;
    }

    private void tripCircuitBreaker(BackendServer server) {
        circuitOpen = true;
        circuitOpenTime = System.currentTimeMillis();

        log.error(
            "{\"event\":\"circuit_open\",\"backend\":\"{}\"}",
            server.getUrl()
        );
    }

    // ------------------------------
    // RETRY
    // ------------------------------
    private ResponseEntity<String> retry(String url, int attempts) {
        for (int i = 1; i <= attempts; i++) {
            try {
                log.warn("{\"event\":\"retry\",\"attempt\":{},\"url\":\"{}\"}", i, url);

                ResponseEntity<String> res =
                        restTemplate.exchange(url, HttpMethod.GET, null, String.class);

                log.info("{\"event\":\"retry_success\",\"url\":\"{}\"}", url);
                return res;

            } catch (Exception ignored) {}
        }

        log.error("{\"event\":\"retry_failed\",\"url\":\"{}\"}", url);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Backend unreachable after retries");
    }

    // ------------------------------
    // MAIN LOGIC
    // ------------------------------
    public ResponseEntity<String> forwardGetRequest(String path) {

        ServletRequestAttributes attr =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attr == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Request context missing");
        }

        var request = attr.getRequest();
        String username = (String) request.getAttribute("user");

        // ---------------- RATE LIMIT ----------------
        if (!userRateLimiter.allow(username)) {
            log.warn("{\"event\":\"rate_limit_user\",\"user\":\"{}\"}", username);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("User rate limit exceeded");
        }

        String clientIp = request.getRemoteAddr();

        if (!rateLimiter.allowRequest(clientIp)) {
            log.warn("{\"event\":\"rate_limit_ip\",\"ip\":\"{}\"}", clientIp);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Rate limit exceeded");
        }

        if (!slidingWindowRateLimiter.allow()) {
            log.warn("{\"event\":\"rate_limit_global\"}");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Global rate limit exceeded");
        }

        // ---------------- CACHE ----------------
        String cacheKey = username + ":" + path;

        String cached = responseCache.get(cacheKey);
        if (cached != null) {
            log.info("{\"event\":\"cache_hit\",\"key\":\"{}\"}", cacheKey);
            return ResponseEntity.ok(cached);
        }

        log.info("{\"event\":\"cache_miss\",\"key\":\"{}\"}", cacheKey);

        boolean skipCache = "no-cache".equalsIgnoreCase(
                request.getHeader("Cache-Control")
        );

        if (!skipCache) {
            String cachedReq = requestCache.get(path);
            if (cachedReq != null) {
                log.info("{\"event\":\"request_cache_hit\",\"path\":\"{}\"}", path);
                return ResponseEntity.ok(cachedReq);
            }
        }

        // ---------------- LOAD BALANCING ----------------
        BackendServer server = strategyManager.getCurrentStrategy().selectServer();

        if (server == null) {
            log.error("{\"event\":\"no_backend_available\"}");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("No healthy backend");
        }

        if (isCircuitOpen()) {
            log.warn("{\"event\":\"circuit_block\"}");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Circuit breaker open");
        }

        String targetUrl = server.getUrl() + path;

        log.info("{\"event\":\"forward\",\"target\":\"{}\"}", targetUrl);

        server.setActiveConnections(server.getActiveConnections() + 1);

        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(targetUrl, HttpMethod.GET, null, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                responseCache.put(cacheKey, response.getBody());
                requestCache.put(path, response.getBody());
            }

            return response;

        } catch (Exception e) {

            log.error("{\"event\":\"forward_failed\",\"target\":\"{}\"}", targetUrl);

            var retryResponse = retry(targetUrl, 2);

            if (retryResponse.getStatusCode().is2xxSuccessful()) {
                return retryResponse;
            }

            tripCircuitBreaker(server);
            return retryResponse;

        } finally {
            server.setActiveConnections(server.getActiveConnections() - 1);
        }
    }
}