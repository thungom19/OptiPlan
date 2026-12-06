
package com.optiplan;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OptimizationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void optimizationApiShouldRunAllThreeAlgorithms() throws Exception {

        String request = """
                {
                    "budget": 50,
                    "projects": [
                        {
                            "id": "P1",
                            "name": "Project A",
                            "cost": 10,
                            "benefit": 60
                        },
                        {
                            "id": "P2",
                            "name": "Project B",
                            "cost": 20,
                            "benefit": 100
                        },
                        {
                            "id": "P3",
                            "name": "Project C",
                            "cost": 30,
                            "benefit": 120
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.length()").value(3))
                .andExpect(jsonPath("$.optimalBenefit").value(220));
    }

    @Test
    void greedyAlgorithmShouldDemonstrateItsApproximationLimitation()
            throws Exception {

        String request = """
                {
                    "budget": 50,
                    "projects": [
                        {
                            "id": "P1",
                            "name": "Project A",
                            "cost": 10,
                            "benefit": 60
                        },
                        {
                            "id": "P2",
                            "name": "Project B",
                            "cost": 20,
                            "benefit": 100
                        },
                        {
                            "id": "P3",
                            "name": "Project C",
                            "cost": 30,
                            "benefit": 120
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].totalBenefit").value(220))
                .andExpect(jsonPath("$.results[1].totalBenefit").value(160))
                .andExpect(jsonPath("$.results[2].totalBenefit").value(220));
    }
}
