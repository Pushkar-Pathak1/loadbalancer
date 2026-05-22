package com.pushkar.loadbalancer.balancer;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.backend.BackendServer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class RandomStrategy implements LoadBalancingStrategy {

    private final BackendRegistry registry;
    private final Random random = new Random();

    @Override
    public BackendServer selectServer() {
        List<BackendServer> healthy = registry.getServers().stream()
                .filter(BackendServer::isHealthy)
                .toList();

        if (healthy.isEmpty()) return null;

        int index = random.nextInt(healthy.size());
        return healthy.get(index);
    }
}
