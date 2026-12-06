
package com.optiplan.controller;

import com.optiplan.service.AlgorithmComparisonService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.optiplan.model.AlgorithmComparisonReport;
import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;

import java.util.List;

@WebMvcTest(OptimizationController.class)
class OptimizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlgorithmComparisonService comparisonService;

    @Test
    void validOptimizationRequestShouldReturnHttp200() throws Exception {

        OptimizationResult result = new OptimizationResult(
                "Dynamic Programming",
                List.of(new Project("P1", "Project One", 100, 200)),
                100,
                200,
                1000
        );

        when(comparisonService.compare(anyList(), anyInt()))
                .thenReturn(new AlgorithmComparisonReport(
                        List.of(result),
                        200
                ));

        String request = """
                {
                    "budget": 100,
                    "projects": [
                        {
                            "id": "P1",
                            "name": "Project One",
                            "cost": 100,
                            "benefit": 200
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());
    }

    @Test
    void optimizationResponseShouldContainOptimalBenefit() throws Exception {

        OptimizationResult result = new OptimizationResult(
                "Dynamic Programming",
                List.of(new Project("P1", "Project One", 100, 200)),
                100,
                200,
                1000
        );

        when(comparisonService.compare(anyList(), anyInt()))
                .thenReturn(new AlgorithmComparisonReport(
                        List.of(result),
                        200
                ));

        String request = """
                {
                    "budget": 100,
                    "projects": [
                        {
                            "id": "P1",
                            "name": "Project One",
                            "cost": 100,
                            "benefit": 200
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.optimalBenefit").value(200));
    }

    @Test
void negativeBudgetShouldReturnStructuredErrorResponse() throws Exception {

    String request = """
            {
                "budget": -100,
                "projects": []
            }
            """;

    mockMvc.perform(post("/api/optimization/compare")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message")
                    .value("Budget must not be negative."))
            .andExpect(jsonPath("$.timestamp").exists());
}


@Test
void multipleValidationErrorsShouldBeReturnedTogether() throws Exception {

    String request = """
            {
                "budget": -100,
                "projects": [
                    {
                        "id": "",
                        "name": "",
                        "cost": 0,
                        "benefit": -50
                    }
                ]
            }
            """;

    mockMvc.perform(post("/api/optimization/compare")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.details.length()").value(5))
            .andExpect(jsonPath("$.details").isArray());
}
    

    @Test
    void missingProjectNameShouldReturnStructuredErrorResponse() throws Exception {

    String request = """
            {
                "budget": 100,
                "projects": [
                    {
                        "id": "P1",
                        "cost": 50,
                        "benefit": 100
                    }
                ]
            }
            """;

    mockMvc.perform(post("/api/optimization/compare")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Bad Request"))
            .andExpect(jsonPath("$.message")
                    .value("Project name must not be blank."))
            .andExpect(jsonPath("$.timestamp").exists());
}

    @Test
    void zeroProjectCostShouldReturnBadRequest() throws Exception {

        String request = """
                {
                    "budget": 100,
                    "projects": [
                        {
                            "id": "P1",
                            "name": "Project One",
                            "cost": 0,
                            "benefit": 200
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativeProjectBenefitShouldReturnBadRequest() throws Exception {

        String request = """
                {
                    "budget": 100,
                    "projects": [
                        {
                            "id": "P1",
                            "name": "Project One",
                            "cost": 50,
                            "benefit": -20
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void moreThanTwentyProjectsShouldReturnBadRequest() throws Exception {

        StringBuilder projects = new StringBuilder();

        for (int i = 1; i <= 21; i++) {
            if (i > 1) {
                projects.append(",");
            }

            projects.append("""
                    {
                        "id": "P%d",
                        "name": "Project %d",
                        "cost": 10,
                        "benefit": 20
                    }
                    """.formatted(i, i));
        }

        String request = """
                {
                    "budget": 100,
                    "projects": [%s]
                }
                """.formatted(projects);

        mockMvc.perform(post("/api/optimization/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }
}
