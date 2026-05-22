package com.pushkar.loadbalancer.ratelimiter;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserRateLimiter {

    private static class Bucket {
        long tokens = 5;
        long lastRefill = System.currentTimeMillis();
    }

    private final Map<String, Bucket> users = new ConcurrentHashMap<>();

    private static final long REFILL_INTERVAL = 1000; // 1 sec
    private static final long MAX_TOKENS = 5;

    public boolean allow(String user) {
        Bucket bucket = users.computeIfAbsent(user, u -> new Bucket());

        long now = System.currentTimeMillis();
        long elapsed = now - bucket.lastRefill;

        long refill = elapsed / REFILL_INTERVAL;
        if (refill > 0) {
            bucket.tokens = Math.min(MAX_TOKENS, bucket.tokens + refill);
            bucket.lastRefill = now;
        }

        if (bucket.tokens > 0) {
            bucket.tokens--;
            return true;
        }

        return false;
    }
}
