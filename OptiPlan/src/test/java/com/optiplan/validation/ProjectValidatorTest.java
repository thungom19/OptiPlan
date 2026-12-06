
package com.optiplan.validation;

import com.optiplan.model.Project;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectValidatorTest {

    @Test
    void acceptsValidProjects() {
        List<Project> projects = List.of(
                new Project("P01", "Infrastructure", 30_000, 90),
                new Project("P02", "Security", 20_000, 70)
        );

        assertDoesNotThrow(
                () -> ProjectValidator.validate(projects, 50_000)
        );
    }

    @Test
    void acceptsEmptyProjectList() {
        assertDoesNotThrow(
                () -> ProjectValidator.validate(List.of(), 50_000)
        );
    }

    @Test
    void acceptsZeroBudget() {
        List<Project> projects = List.of(
                new Project("P01", "Infrastructure", 30_000, 90)
        );

        assertDoesNotThrow(
                () -> ProjectValidator.validate(projects, 0)
        );
    }

    @Test
    void rejectsNullProjectList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ProjectValidator.validate(null, 50_000)
        );
    }

    @Test
    void rejectsNegativeBudget() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ProjectValidator.validate(List.of(), -1)
        );
    }

    @Test
    void rejectsNullProjectEntry() {
        List<Project> projects = java.util.Arrays.asList(
                new Project("P01", "Infrastructure", 30_000, 90),
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ProjectValidator.validate(projects, 50_000)
        );
    }

    @Test
    void rejectsDuplicateProjectIds() {
        List<Project> projects = List.of(
                new Project("P01", "Infrastructure", 30_000, 90),
                new Project("P01", "Security", 20_000, 70)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ProjectValidator.validate(projects, 50_000)
        );
    }
}
