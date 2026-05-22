package com.pushkar.loadbalancer.cache;

public class CacheEntry {
    private final String body;
    private final long timestamp;

    public CacheEntry(String body) {
        this.body = body;
        this.timestamp = System.currentTimeMillis();
    }

    public String getBody() {
        return body;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
