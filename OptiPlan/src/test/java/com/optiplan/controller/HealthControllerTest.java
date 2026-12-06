
package com.optiplan.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointShouldReturnHttp200() throws Exception {

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void healthEndpointShouldReturnCorrectApplicationName()
            throws Exception {

        mockMvc.perform(get("/api/health"))
                .andExpect(jsonPath("$.application")
                        .value("OptiPlan"));
    }

    @Test
    void healthEndpointShouldReturnUpStatus()
            throws Exception {

        mockMvc.perform(get("/api/health"))
                .andExpect(jsonPath("$.status")
                        .value("UP"));
    }

    @Test
    void healthEndpointShouldReturnCorrectMessage()
            throws Exception {

        mockMvc.perform(get("/api/health"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "OptiPlan API is running successfully."
                        ));
    }
}
