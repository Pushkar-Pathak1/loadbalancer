package com.pushkar.loadbalancer.balancer;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.backend.BackendServer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@RequiredArgsConstructor
public class WeightedRoundRobinStrategy implements LoadBalancingStrategy {

    private final BackendRegistry registry;
    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public BackendServer selectServer() {

        List<BackendServer> healthy = registry.getServers().stream()
                .filter(BackendServer::isHealthy)
                .toList();

        if (healthy.isEmpty()) return null;

        List<BackendServer> expanded = new ArrayList<>();

        for (BackendServer server : healthy) {
            for (int i = 0; i < server.getWeight(); i++) {
                expanded.add(server);
            }
        }

        int index = counter.getAndIncrement() % expanded.size();
        return expanded.get(index);
    }
}
