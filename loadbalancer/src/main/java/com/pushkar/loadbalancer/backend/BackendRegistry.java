package com.pushkar.loadbalancer.backend;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class BackendRegistry {

    private final List<BackendServer> servers = new ArrayList<>();

    public void registerServer(String url, int weight) {
        servers.add(new BackendServer(url, true, 0, weight));
    }

    public List<BackendServer> getServers() {
        return servers;
    }
}
