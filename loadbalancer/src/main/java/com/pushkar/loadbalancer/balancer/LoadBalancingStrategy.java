package com.pushkar.loadbalancer.balancer;

import com.pushkar.loadbalancer.backend.BackendServer;

public interface LoadBalancingStrategy {

    BackendServer selectServer();
}
