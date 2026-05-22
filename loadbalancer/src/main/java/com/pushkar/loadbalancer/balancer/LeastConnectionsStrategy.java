package com.pushkar.loadbalancer.balancer;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.backend.BackendServer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LeastConnectionsStrategy implements LoadBalancingStrategy {

    private final BackendRegistry registry;

    @Override
    public BackendServer selectServer() {

        return registry.getServers().stream()
                .filter(BackendServer::isHealthy) // only choose healthy servers
                .min((a, b) -> Integer.compare(a.getActiveConnections(), b.getActiveConnections()))
                .orElse(null);
    }
}
