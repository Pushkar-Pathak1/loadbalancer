package com.pushkar.loadbalancer.controller;

import com.pushkar.loadbalancer.proxy.RequestForwarder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProxyController {

    private final RequestForwarder forwarder;

    @GetMapping("/proxy/{path}")
    public ResponseEntity<String> proxy(@PathVariable String path) {
        return forwarder.forwardGetRequest("/" + path);
    }
}
