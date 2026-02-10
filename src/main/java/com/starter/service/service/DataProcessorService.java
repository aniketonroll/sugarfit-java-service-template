package com.starter.service.service;

import com.starter.service.dto.request.ProcessDataRequest;
import com.starter.service.dto.response.ProcessDataResponse;
import com.starter.service.model.ProcessingStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Core business-logic service for data processing.
 */
@Service
public class DataProcessorService {

    private static final Logger log = LoggerFactory.getLogger(DataProcessorService.class);

    private final Counter processedCounter;

    public DataProcessorService(MeterRegistry meterRegistry) {
        this.processedCounter = Counter.builder("data.processed.total")
                .description("Total number of data processing requests")
                .register(meterRegistry);
    }

    /**
     * Process a data request and return the outcome.
     *
     * @param request validated inbound request
     * @return processing result with generated request ID
     */
    public ProcessDataResponse process(ProcessDataRequest request) {
        String requestId = UUID.randomUUID().toString();

        log.info("Processing data for userId={} value={} requestId={}",
                request.userId(), request.value(), requestId);

        processedCounter.increment();

        log.info("Successfully processed requestId={}", requestId);

        return new ProcessDataResponse(
                ProcessingStatus.SUCCESS.name(),
                requestId
        );
    }
}
