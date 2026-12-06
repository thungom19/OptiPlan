
package com.optiplan.algorithm;

import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DynamicProgrammingOptimizerTest {

    private final DynamicProgrammingOptimizer optimizer =
            new DynamicProgrammingOptimizer();

    @Test
    void findsOptimalAllocation() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 2, 6),
                new Project("B", "Project B", 3, 10),
                new Project("C", "Project C", 4, 12)
        );

        OptimizationResult result = optimizer.optimize(projects, 5);

        assertEquals(5, result.totalCost());
        assertEquals(16, result.totalBenefit());

        assertEquals(
                List.of("A", "B"),
                result.selectedProjects()
                        .stream()
                        .map(Project::id)
                        .toList()
        );
    }

    @Test
    void returnsEmptyAllocationForEmptyProjectList() {

        OptimizationResult result =
                optimizer.optimize(List.of(), 100);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void returnsEmptyAllocationWhenBudgetIsZero() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 50),
                new Project("B", "Project B", 20, 80)
        );

        OptimizationResult result = optimizer.optimize(projects, 0);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void returnsEmptyAllocationWhenNoProjectFits() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 100, 200),
                new Project("B", "Project B", 150, 300)
        );

        OptimizationResult result = optimizer.optimize(projects, 50);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void rejectsNegativeBudget() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 50)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> optimizer.optimize(projects, -1)
        );
    }

    @Test
    void rejectsDuplicateProjectIds() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 50),
                new Project("A", "Project B", 20, 80)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> optimizer.optimize(projects, 100)
        );
    }

    @Test
    void doesNotModifyOriginalProjectList() {

        List<Project> projects = new ArrayList<>(List.of(
                new Project("C", "Project C", 4, 12),
                new Project("A", "Project A", 2, 6),
                new Project("B", "Project B", 3, 10)
        ));

        List<Project> originalOrder = new ArrayList<>(projects);

        optimizer.optimize(projects, 5);

        assertEquals(originalOrder, projects);
    }

    @Test
    void matchesBruteForceOptimalBenefit() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 60),
                new Project("B", "Project B", 20, 100),
                new Project("C", "Project C", 30, 120)
        );

        OptimizationResult dpResult =
                new DynamicProgrammingOptimizer().optimize(projects, 50);

        OptimizationResult bruteForceResult =
                new BruteForceOptimizer().optimize(projects, 50);

        assertEquals(
                bruteForceResult.totalBenefit(),
                dpResult.totalBenefit()
        );

        assertEquals(
                bruteForceResult.totalCost(),
                dpResult.totalCost()
        );
    }

    @Test
    void prefersExclusionWhenIncludingProjectDoesNotImproveBenefit() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 5, 10),
                new Project("B", "Project B", 5, 10)
        );

        OptimizationResult result = optimizer.optimize(projects, 5);

        assertEquals(10, result.totalBenefit());
        assertEquals(5, result.totalCost());

        // The DP backtracking rule prefers exclusion on equal benefit.
        assertEquals(
                List.of("A"),
                result.selectedProjects()
                        .stream()
                        .map(Project::id)
                        .toList()
        );
    }
}
