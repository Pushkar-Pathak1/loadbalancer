package com.pushkar.loadbalancer.controller;

import com.pushkar.loadbalancer.balancer.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/lb")
public class StrategyController {

    private final StrategyManager strategyManager;
    private final RoundRobinStrategy roundRobinStrategy;
    private final LeastConnectionsStrategy leastConnectionsStrategy;
    private final WeightedRoundRobinStrategy weightedRoundRobinStrategy;
    private final RandomStrategy randomStrategy;
    private final IpHashStrategy ipHashStrategy;

    @PostMapping("/setStrategy")
    public ResponseEntity<String> setStrategy(@RequestParam String type) {

        switch (type.toLowerCase()) {
            case "round_robin":
                strategyManager.setCurrentStrategy(roundRobinStrategy);
                return ResponseEntity.ok("Strategy set to Round Robin");

            case "least_connections":
                strategyManager.setCurrentStrategy(leastConnectionsStrategy);
                return ResponseEntity.ok("Strategy set to Least Connections");

            case "weighted":
                strategyManager.setCurrentStrategy(weightedRoundRobinStrategy);
                return ResponseEntity.ok("Strategy set to Weighted Round Robin");

            case "random":
                strategyManager.setCurrentStrategy(randomStrategy);
                return ResponseEntity.ok("Strategy set to Random");

            case "ip_hash":
                strategyManager.setCurrentStrategy(ipHashStrategy);
                return ResponseEntity.ok("Strategy set to IP Hash");

            default:
                return ResponseEntity.badRequest()
                        .body("Unknown strategy: " + type);
        }
    }

    @GetMapping("/current")
    public String current() {
        return "Current strategy = " + strategyManager.getCurrentStrategy().getClass().getSimpleName();
    }
}
