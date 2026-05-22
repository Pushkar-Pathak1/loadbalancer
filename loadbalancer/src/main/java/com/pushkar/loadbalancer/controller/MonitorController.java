package com.pushkar.loadbalancer.controller;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.balancer.StrategyManager;
import com.pushkar.loadbalancer.ratelimiter.TokenBucketRateLimiter;
import com.pushkar.loadbalancer.ratelimiter.SlidingWindowRateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequiredArgsConstructor
public class MonitorController {

    private final BackendRegistry registry;
    private final StrategyManager strategyManager;
    private final TokenBucketRateLimiter tokenLimiter;
    private final SlidingWindowRateLimiter slidingLimiter;

    @GetMapping("/monitor/status")
    public Map<String, Object> getStatus() {

        Map<String, Object> response = new HashMap<>();

        response.put("strategy", strategyManager.getCurrentStrategy().getClass().getSimpleName());
        response.put("backends", registry.getServers());

        response.put("token_bucket", Map.of(
                "max_tokens", 5,
                "refill_rate", 1,
                "buckets_size", tokenLimiter.getBucketCount()
        ));

        response.put("sliding_window", Map.of(
                "max_requests", 5,
                "current_requests", slidingLimiter.getCurrentRequestCount(),
                "window_ms", 2000
        ));

        response.put("circuit_breakers",
                registry.getServers().stream().map(s -> Map.of(
                        "url", s.getUrl(),
                        "state", s.getCircuitBreaker().getState().toString()
                )).toList()
        );

        return response;
    }
}
