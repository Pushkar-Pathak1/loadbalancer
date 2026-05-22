package com.pushkar.loadbalancer.proxy;

import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ResponseCache {

    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static final long TTL = 10_000; // 10 seconds

    public String get(String key) {
        CacheEntry entry = cache.get(key);

        if (entry == null) return null;

        if (entry.isExpired()) {
            cache.remove(key);
            return null;
        }

        return entry.getBody();
    }

    public void put(String key, String body) {
        cache.put(key, new CacheEntry(body, TTL));
    }
}
