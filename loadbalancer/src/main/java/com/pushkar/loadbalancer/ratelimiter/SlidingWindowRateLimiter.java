package com.pushkar.loadbalancer.ratelimiter;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

@Component
public class SlidingWindowRateLimiter {

    private final int MAX_REQUESTS = 5;
    private final long WINDOW_SIZE_MS = 2000;

    private final LinkedList<Long> requestTimes = new LinkedList<>();

    public synchronized boolean allow() {
        long current = System.currentTimeMillis();

        while (!requestTimes.isEmpty() && current - requestTimes.peekFirst() > WINDOW_SIZE_MS) {
            requestTimes.pollFirst();
        }

        if (requestTimes.size() >= MAX_REQUESTS) {
            return false;
        }

        requestTimes.addLast(current);
        return true;
    }

    // -------------------------------------------
    // DEBUG INFO FOR MONITORING DASHBOARD
    // -------------------------------------------
    public synchronized Map<String, Object> debug() {
        Map<String, Object> m = new HashMap<>();
        m.put("currentRequests", requestTimes.size());
        m.put("windowSizeMs", WINDOW_SIZE_MS);
        m.put("maxRequestsAllowed", MAX_REQUESTS);
        return m;
    }

    public synchronized int getCurrentRequestCount() {
        return requestTimes.size();
    }
}
