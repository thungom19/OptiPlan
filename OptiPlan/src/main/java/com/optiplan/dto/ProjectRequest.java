
package com.optiplan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProjectRequest(

        @NotBlank(message = "Project ID must not be blank.")
        String id,

        @NotBlank(message = "Project name must not be blank.")
        String name,

        @NotNull(message = "Project cost is required.")
        @Min(value = 1, message = "Project cost must be greater than zero.")
        Integer cost,

        @NotNull(message = "Project benefit is required.")
        @Min(value = 0, message = "Project benefit must not be negative.")
        Integer benefit

) {
}
