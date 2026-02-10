package com.starter.service.dto.response;

/**
 * Response returned after successful data processing.
 */
public record ProcessDataResponse(
        String status,
        String requestId
) {
}
