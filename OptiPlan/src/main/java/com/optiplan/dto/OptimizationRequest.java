
package com.optiplan.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OptimizationRequest(

        @NotNull(message = "Budget is required.")
        @Min(value = 0, message = "Budget must not be negative.")
        @Max(value = 1_000_000,
                message = "Budget must not exceed 1,000,000.")
        Integer budget,

        @NotNull(message = "Project list is required.")
        @Size(max = 20,
                message = "A maximum of 20 projects is allowed.")
        List<@NotNull(message = "Project list must not contain null entries.")
                @Valid ProjectRequest> projects

) {
}
