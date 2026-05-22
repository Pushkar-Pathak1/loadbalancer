package com.pushkar.loadbalancer.balancer;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.backend.BackendServer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class IpHashStrategy implements LoadBalancingStrategy {

    private final BackendRegistry registry;

    @Override
    public BackendServer selectServer() {
        List<BackendServer> healthy = registry.getServers().stream()
                .filter(BackendServer::isHealthy)
                .toList();

        if (healthy.isEmpty()) return null;

        // Fallback: no HTTP request context available here, use static IP
        String clientIp = "127.0.0.1";

        int index = Math.abs(clientIp.hashCode()) % healthy.size();
        return healthy.get(index);
    }
}
