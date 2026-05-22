package com.pushkar.loadbalancer.balancer;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.backend.BackendServer;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RoundRobinStrategy implements LoadBalancingStrategy {

    private final BackendRegistry registry;
    private final AtomicInteger counter = new AtomicInteger(0);

    public RoundRobinStrategy(BackendRegistry registry) {
        this.registry = registry;
    }

    @Override
    public BackendServer selectServer() {

        var healthyServers = registry.getServers().stream()
                .filter(BackendServer::isHealthy)
                .toList();

        if (healthyServers.isEmpty()) {
            return null;
        }

        int index = counter.getAndIncrement() % healthyServers.size();
        return healthyServers.get(index);
    }

}
