package com.observa.demo.controller;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/demo")
public class DemoController {

    @GetMapping("/success")
    public Map<String, String> success() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", "Demo request completed successfully");
        return response;
    }

    @GetMapping("/error")
    public ResponseEntity<Map<String, String>> error() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "ERROR");
        response.put("message", "Demo request failed");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @GetMapping("/slow")
    public Map<String, String> slow() throws InterruptedException {
        Thread.sleep(Duration.ofSeconds(2));
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", "Slow demo request completed");
        return response;
    }
}
