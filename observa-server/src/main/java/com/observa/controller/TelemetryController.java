package com.observa.controller;

import java.util.Map;

import com.observa.dto.RequestTelemetryDto;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telemetry")
public class TelemetryController {

    private static final Logger log = LoggerFactory.getLogger(TelemetryController.class);

    @PostMapping("/requests")
    public Map<String, String> receiveRequestTelemetry(@Valid @RequestBody RequestTelemetryDto telemetry) {
        log.info("Received request telemetry: method={} uri={} status={} durationMs={}",
                telemetry.method(), telemetry.uri(), telemetry.status(), telemetry.durationMs());
        return Map.of("status", "RECEIVED");
    }
}
