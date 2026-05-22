package com.pushkar.loadbalancer.backend;

import com.pushkar.loadbalancer.circuit.CircuitBreaker;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BackendServer {

    private String url;
    private boolean healthy = true;
    private int activeConnections = 0;
    private int weight = 1; // default weight

    public BackendServer(String url) {
        this.url = url;
    }
    private final CircuitBreaker circuitBreaker = new CircuitBreaker();
public CircuitBreaker getCircuitBreaker() { return circuitBreaker; }

}
