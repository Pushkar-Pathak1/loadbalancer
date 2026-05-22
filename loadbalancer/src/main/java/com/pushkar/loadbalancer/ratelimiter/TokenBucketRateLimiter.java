package com.pushkar.loadbalancer.ratelimiter;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenBucketRateLimiter {

    private final int MAX_TOKENS = 5; // Allow 5 requests
    private final int REFILL_RATE = 1; // Add 1 token per second

    private record Bucket(int tokens, long lastRefillTime) {
    }

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public synchronized boolean allowRequest(String clientIp) {
        long currentTime = System.currentTimeMillis();
        Bucket bucket = buckets.getOrDefault(clientIp, new Bucket(MAX_TOKENS, currentTime));

        int tokens = bucket.tokens;
        long lastRefill = bucket.lastRefillTime;

        // refill tokens
        long elapsedSeconds = (currentTime - lastRefill) / 1000;
        if (elapsedSeconds > 0) {
            tokens = Math.min(MAX_TOKENS, tokens + (int) elapsedSeconds * REFILL_RATE);
            lastRefill = currentTime;
        }

        if (tokens == 0) {
            return false; // rate limit exceeded
        }

        buckets.put(clientIp, new Bucket(tokens - 1, lastRefill));
        return true;
    }

    public Map<String, Object> debug() {
        Map<String, Object> m = new HashMap<>();
        m.put("buckets", buckets);
        return m;
    }

    public int getBucketCount() {
        return buckets.size();
    }

}
