
package com.optiplan.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(
        name = "System Health",
        description = "Endpoints for monitoring OptiPlan API availability."
)
public class HealthController {

    @Operation(
            summary = "Check API health",
            description = """
                    Checks whether the OptiPlan API is running.
                    Returns the application name, current status
                    and a descriptive message.
                    """
    )
    @GetMapping("/health")
    public Map<String, String> checkHealth() {
        return Map.of(
                "application", "OptiPlan",
                "status", "UP",
                "message", "OptiPlan API is running successfully."
        );
    }
}
