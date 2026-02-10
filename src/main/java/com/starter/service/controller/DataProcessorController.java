package com.starter.service.controller;

import com.starter.service.dto.request.ProcessDataRequest;
import com.starter.service.dto.response.ProcessDataResponse;
import com.starter.service.service.DataProcessorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the data-processing endpoint.
 */
@RestController
public class DataProcessorController {

    private final DataProcessorService dataProcessorService;

    public DataProcessorController(DataProcessorService dataProcessorService) {
        this.dataProcessorService = dataProcessorService;
    }

    @PostMapping("/example")
    public ResponseEntity<ProcessDataResponse> processData(
            @Valid @RequestBody ProcessDataRequest request) {
        ProcessDataResponse response = dataProcessorService.process(request);
        return ResponseEntity.ok(response);
    }
}
