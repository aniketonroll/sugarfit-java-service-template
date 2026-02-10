package com.starter.service.service;

import com.starter.service.dto.request.ProcessDataRequest;
import com.starter.service.dto.response.ProcessDataResponse;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataProcessorServiceTest {

    private DataProcessorService service;

    @BeforeEach
    void setUp() {
        service = new DataProcessorService(new SimpleMeterRegistry());
    }

    @Test
    @DisplayName("process() returns SUCCESS status and a non-null requestId")
    void processReturnsSuccessWithRequestId() {
        ProcessDataRequest request = new ProcessDataRequest("user-1", 42);

        ProcessDataResponse response = service.process(request);

        assertEquals("SUCCESS", response.status());
        assertNotNull(response.requestId());
        assertFalse(response.requestId().isBlank());
    }

    @Test
    @DisplayName("process() generates unique requestIds for each call")
    void processGeneratesUniqueRequestIds() {
        ProcessDataRequest request = new ProcessDataRequest("user-1", 10);

        ProcessDataResponse first = service.process(request);
        ProcessDataResponse second = service.process(request);

        assertNotEquals(first.requestId(), second.requestId());
    }
}
