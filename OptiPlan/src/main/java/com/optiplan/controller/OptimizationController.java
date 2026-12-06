
package com.optiplan.controller;

import com.optiplan.dto.OptimizationRequest;
import com.optiplan.model.AlgorithmComparisonReport;
import com.optiplan.model.Project;
import com.optiplan.service.AlgorithmComparisonService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/optimization")
@Tag(
        name = "Optimization",
        description = "Operations for optimizing project resource allocation."
)
public class OptimizationController {

    private final AlgorithmComparisonService comparisonService;

    public OptimizationController(
            AlgorithmComparisonService comparisonService
    ) {
        this.comparisonService = comparisonService;
    }

    @Operation(
            summary = "Compare optimization algorithms",
            description = """
                    Evaluates project proposals against a specified budget
                    using Brute Force, Greedy and Dynamic Programming.

                    Brute Force and Dynamic Programming provide exact
                    solutions. Greedy provides an approximation.

                    The response includes each algorithm's selected projects,
                    total cost, total benefit and execution time.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Optimization completed successfully."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error."
            )
    })
    @PostMapping(
            value = "/compare",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AlgorithmComparisonReport compare(
            @Valid @RequestBody OptimizationRequest request
    ) {
        List<Project> projects = request.projects()
                .stream()
                .map(projectRequest -> new Project(
                        projectRequest.id(),
                        projectRequest.name(),
                        projectRequest.cost(),
                        projectRequest.benefit()
                ))
                .toList();

        return comparisonService.compare(
                projects,
                request.budget()
        );
    }
}
