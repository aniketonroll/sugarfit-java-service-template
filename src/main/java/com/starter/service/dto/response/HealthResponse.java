package com.starter.service.dto.response;

import java.time.Instant;

/**
 * Custom health response complementing the Actuator /actuator/health endpoint.
 */
public record HealthResponse(
        String status,
        String version,
        Instant timestamp
) {
}
