package com.starter.service.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DataProcessorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /example with valid body returns SUCCESS and a requestId")
    void validRequestReturnsSuccess() throws Exception {
        String body = """
                {
                    "userId": "123",
                    "value": 42
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.requestId").exists());
    }

    @Test
    @DisplayName("POST /example with missing userId returns 400")
    void missingUserIdReturns400() throws Exception {
        String body = """
                {
                    "value": 42
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("userId"));
    }

    @Test
    @DisplayName("POST /example with missing value returns 400")
    void missingValueReturns400() throws Exception {
        String body = """
                {
                    "userId": "123"
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    @DisplayName("POST /example with negative value returns 400")
    void negativeValueReturns400() throws Exception {
        String body = """
                {
                    "userId": "123",
                    "value": -1
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    @DisplayName("POST /example with empty body returns 400")
    void emptyBodyReturns400() throws Exception {
        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /example with malformed JSON returns 400")
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Response contains X-Request-Id header")
    void responseContainsRequestIdHeader() throws Exception {
        String body = """
                {
                    "userId": "123",
                    "value": 42
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(header().exists("X-Request-Id"));
    }

    @Test
    @DisplayName("Propagated X-Request-Id is echoed back")
    void propagatedRequestIdIsEchoed() throws Exception {
        String body = """
                {
                    "userId": "123",
                    "value": 42
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Request-Id", "trace-abc-123")
                        .content(body))
                .andExpect(header().string("X-Request-Id", "trace-abc-123"));
    }
}
