package com.starter.service.controller;

import com.starter.service.dto.response.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

/**
 * Lightweight health endpoint for load-balancer probes and uptime monitoring.
 */
@RestController
public class HealthController {

    private final String applicationVersion;

    public HealthController(
            @Value("${app.version:0.1.0}") String applicationVersion) {
        this.applicationVersion = applicationVersion;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(
                new HealthResponse("UP", applicationVersion, Instant.now())
        );
    }
}
