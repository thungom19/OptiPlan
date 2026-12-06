
package com.optiplan.validation;

import com.optiplan.model.Project;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Validates project collections and optimization inputs.
 */
public final class ProjectValidator {

    private ProjectValidator() {
        // Prevent instantiation of this utility class.
    }

    /**
     * Validates a project collection and its budget.
     *
     * @param projects projects to be considered
     * @param budget available financial budget
     * @throws IllegalArgumentException if the input is invalid
     */
    public static void validate(List<Project> projects, int budget) {

        if (projects == null) {
            throw new IllegalArgumentException(
                    "Project list must not be null."
            );
        }

        if (budget < 0) {
            throw new IllegalArgumentException(
                    "Budget must not be negative."
            );
        }

        Set<String> projectIds = new HashSet<>();

        for (Project project : projects) {

            if (project == null) {
                throw new IllegalArgumentException(
                        "Project list must not contain null entries."
                );
            }

            if (!projectIds.add(project.id())) {
                throw new IllegalArgumentException(
                        "Duplicate project ID: " + project.id()
                );
            }
        }
    }
}
