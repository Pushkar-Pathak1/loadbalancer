package com.pushkar.loadbalancer.proxy;

public class CacheEntry {
    private final String body;
    private final long expiryTime;

    public CacheEntry(String body, long ttlMs) {
        this.body = body;
        this.expiryTime = System.currentTimeMillis() + ttlMs;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }

    public String getBody() {
        return body;
    }
}
