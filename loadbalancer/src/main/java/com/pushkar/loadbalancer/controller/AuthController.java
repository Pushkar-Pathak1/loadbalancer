package com.pushkar.loadbalancer.controller;

import com.pushkar.loadbalancer.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> req) {

        String username = req.get("username");
        String password = req.get("password");

        // simple logic (week 4)
        if (!password.equals("12345")) {
            return Map.of("error", "Invalid credentials");
        }

        String token = jwtUtil.generateToken(username);

        return Map.of(
                "username", username,
                "token", token
        );
    }
}
