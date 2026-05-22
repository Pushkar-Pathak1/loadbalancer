package com.pushkar.loadbalancer.cache;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RequestCache {

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private final long EXPIRATION_MS = 5000; // 5 seconds TTL

    public String get(String key) {
        CacheEntry entry = cache.get(key);

        if (entry == null) return null;

        long age = System.currentTimeMillis() - entry.getTimestamp();

        if (age > EXPIRATION_MS) {
            cache.remove(key);
            return null;
        }

        return entry.getBody();
    }

    public void put(String key, String value) {
        cache.put(key, new CacheEntry(value));
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }
}
