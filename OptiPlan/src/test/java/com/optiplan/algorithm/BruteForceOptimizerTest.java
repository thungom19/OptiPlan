
package com.optiplan.algorithm;

import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BruteForceOptimizerTest {

    private final BruteForceOptimizer optimizer =
            new BruteForceOptimizer();

    @Test
    void findsOptimalAllocation() {

        List<Project> projects = List.of(
                new Project("P01", "Infrastructure", 30_000, 90),
                new Project("P02", "Security", 20_000, 70),
                new Project("P03", "Research", 50_000, 120),
                new Project("P04", "Training", 10_000, 40),
                new Project("P05", "Development", 40_000, 100)
        );

        OptimizationResult result =
                optimizer.optimize(projects, 100_000);

        assertEquals(100_000, result.totalCost());
        assertEquals(300, result.totalBenefit());

        Set<String> selectedIds = result.selectedProjects()
                .stream()
                .map(Project::id)
                .collect(Collectors.toSet());

        assertEquals(
                Set.of("P01", "P02", "P04", "P05"),
                selectedIds
        );

        assertEquals("Brute Force", result.algorithmName());
    }

    @Test
    void returnsEmptyAllocationWhenNoProjectsAreProvided() {

        OptimizationResult result =
                optimizer.optimize(List.of(), 50_000);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void returnsEmptyAllocationWhenNoProjectFitsBudget() {

        List<Project> projects = List.of(
                new Project("P01", "Infrastructure", 30_000, 90),
                new Project("P02", "Security", 20_000, 70)
        );

        OptimizationResult result =
                optimizer.optimize(projects, 10_000);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void rejectsNegativeBudget() {

        assertThrows(
                IllegalArgumentException.class,
                () -> optimizer.optimize(List.of(), -1)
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
                () -> optimizer.optimize(projects, 100_000)
        );
    }

    @Test
    void doesNotModifyOriginalProjectList() {

        List<Project> projects = new ArrayList<>(List.of(
                new Project("P01", "Infrastructure", 30_000, 90),
                new Project("P02", "Security", 20_000, 70)
        ));

        List<Project> original = new ArrayList<>(projects);

        optimizer.optimize(projects, 50_000);

        assertEquals(original, projects);
    }

    @Test
    void prefersLowerCostWhenBenefitsAreEqual() {

        List<Project> projects = List.of(
                new Project("P01", "Expensive", 30_000, 100),
                new Project("P02", "Affordable", 20_000, 100)
        );

        OptimizationResult result =
                optimizer.optimize(projects, 30_000);

        assertEquals(100, result.totalBenefit());
        assertEquals(20_000, result.totalCost());
        assertEquals("P02", result.selectedProjects().get(0).id());
    }
}
