package com.starter.service.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Inbound request payload for the data-processing endpoint.
 */
public record ProcessDataRequest(

        @NotBlank(message = "userId must not be blank")
        String userId,

        @NotNull(message = "value must not be null")
        @Min(value = 0, message = "value must be non-negative")
        Integer value
) {
}
