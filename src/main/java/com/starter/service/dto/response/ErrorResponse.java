package com.starter.service.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Standardised error envelope returned for all 4xx / 5xx responses.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String requestId,
        List<FieldError> fieldErrors
) {

    public record FieldError(String field, String message) {
    }

    /**
     * Convenience factory for non-validation errors.
     */
    public static ErrorResponse of(int status, String error, String message, String path, String requestId) {
        return new ErrorResponse(Instant.now(), status, error, message, path, requestId, List.of());
    }

    /**
     * Convenience factory for validation errors (includes per-field details).
     */
    public static ErrorResponse ofValidation(int status, String error, String message,
                                             String path, String requestId,
                                             List<FieldError> fieldErrors) {
        return new ErrorResponse(Instant.now(), status, error, message, path, requestId, fieldErrors);
    }
}
