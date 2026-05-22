package com.pushkar.loadbalancer.circuit;

public class CircuitBreaker {

    public enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private State state = State.CLOSED;
    private int failureCount = 0;

    private final int failureThreshold = 3;
    private final long openTimeoutMs = 5000; // 5 seconds
    private long lastOpenTime = 0;

    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();

        switch (state) {
            case OPEN:
                if (now - lastOpenTime > openTimeoutMs) {
                    state = State.HALF_OPEN; // Try again
                    return true;
                }
                return false;

            case HALF_OPEN:
                return true; // Allow one test request

            case CLOSED:
            default:
                return true;
        }
    }

    public synchronized void recordSuccess() {
        state = State.CLOSED;
        failureCount = 0;
    }

    public synchronized void recordFailure() {
        failureCount++;

        if (failureCount >= failureThreshold) {
            state = State.OPEN;
            lastOpenTime = System.currentTimeMillis();
        }
    }

    public State getState() {
        return state;
    }
}
