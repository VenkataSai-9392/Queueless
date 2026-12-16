package com.queueless.controller;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Root and health endpoints for QueueLess API diagnostics.
 */
@RestController
public class HomeController {

    @GetMapping({"/", "/api/health"})
    public Map<String, Object> health() {
        return Map.of(
                "service", "QueueLess Smart Queue Management API",
                "status", "UP",
                "timestamp", Instant.now().toString(),
                "aiPrediction", "ENABLED",
                "organizationTypes", List.of("HOSPITAL", "CLINIC", "BANK", "GOVERNMENT", "SERVICE_CENTRE")
        );
    }
}
