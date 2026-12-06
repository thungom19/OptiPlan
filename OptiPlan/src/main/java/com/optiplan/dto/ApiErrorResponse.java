
package com.optiplan.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ApiErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        List<String> details
) {
    public ApiErrorResponse {
        if (status < 400 || status > 599) {
            throw new IllegalArgumentException(
                    "Error status must be between 400 and 599."
            );
        }

        if (error == null || error.isBlank()) {
            throw new IllegalArgumentException(
                    "Error description must not be blank."
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Error message must not be blank."
            );
        }

        if (timestamp == null) {
            throw new IllegalArgumentException(
                    "Timestamp must not be null."
            );
        }

        if (details == null) {
            throw new IllegalArgumentException(
                    "Error details must not be null."
            );
        }

        details = List.copyOf(details);
    }
}
