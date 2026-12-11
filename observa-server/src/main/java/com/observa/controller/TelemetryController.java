package com.observa.controller;

import java.util.Map;

import com.observa.dto.RequestTelemetryDto;
import com.observa.security.ApiKeyPrincipal;
import com.observa.service.ITelemetryService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telemetry")
public class TelemetryController {

    private static final Logger log = LoggerFactory.getLogger(TelemetryController.class);

    private final ITelemetryService telemetryService;

    public TelemetryController(ITelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @PostMapping("/requests")
    public Map<String, String> receiveRequestTelemetry(@AuthenticationPrincipal ApiKeyPrincipal principal,
                                                       @Valid @RequestBody RequestTelemetryDto telemetry) {
        log.info("Received request telemetry: environmentId={} method={} uri={} status={} durationMs={}",
                principal.environmentId(), telemetry.method(), telemetry.uri(), telemetry.status(),
                telemetry.durationMs());
        telemetryService.ingestTelemetry(principal.environmentId(), telemetry);
        return Map.of("status", "RECEIVED");
    }
}
