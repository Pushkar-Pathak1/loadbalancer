package com.pushkar.loadbalancer.balancer;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@Getter @Setter
public class StrategyManager {

    private LoadBalancingStrategy currentStrategy;

    // Set default strategy here (Round Robin)
    public StrategyManager(RoundRobinStrategy roundRobinStrategy) {
        this.currentStrategy = roundRobinStrategy;
    }
}
