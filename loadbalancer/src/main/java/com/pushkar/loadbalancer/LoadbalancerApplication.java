package com.pushkar.loadbalancer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.pushkar.loadbalancer.backend.BackendRegistry;

@SpringBootApplication
@EnableScheduling
public class LoadbalancerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoadbalancerApplication.class, args);
	}

	@Bean
	public CommandLineRunner initServers(BackendRegistry registry) {
		return args -> {
			registry.registerServer("http://localhost:9001", 5);
			registry.registerServer("http://localhost:9002", 3);
			registry.registerServer("http://localhost:9003", 1);
		};
	}

}
