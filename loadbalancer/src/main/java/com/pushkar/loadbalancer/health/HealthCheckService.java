package com.pushkar.loadbalancer.health;

import com.pushkar.loadbalancer.backend.BackendRegistry;
import com.pushkar.loadbalancer.backend.BackendServer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class HealthCheckService {

    private final BackendRegistry registry;

    private final RestTemplate restTemplate = new RestTemplate();

    // Runs every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void checkHealth() {
             //System.out.println("⏳ Running scheduled health check...");
        for (BackendServer server : registry.getServers()) {

            String healthUrl = server.getUrl() + "/health.json";


            try {
                ResponseEntity<String> res = restTemplate.exchange(
                        healthUrl,
                        HttpMethod.GET,
                        null,
                        String.class
                );

                if (res.getStatusCode().is2xxSuccessful()) {
                    if (!server.isHealthy()) {
                        System.out.println("💚 Server recovered: " + server.getUrl());
                    }
                    server.setHealthy(true);
                } else {
                    System.out.println("💔 Server unhealthy: " + server.getUrl());
                    server.setHealthy(false);
                }

            } catch (Exception e) {
                System.out.println("❌ Server DOWN: " + server.getUrl());
                server.setHealthy(false);
            }
        }
    }
}
