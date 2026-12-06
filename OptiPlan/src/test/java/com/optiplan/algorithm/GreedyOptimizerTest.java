
package com.optiplan.algorithm;

import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GreedyOptimizerTest {

    private final GreedyOptimizer optimizer = new GreedyOptimizer();

    @Test
    void selectsProjectsWithHighestBenefitToCostRatio() {

        List<Project> projects = List.of(
                new Project("P01", "Project A", 10, 60),
                new Project("P02", "Project B", 20, 100),
                new Project("P03", "Project C", 30, 120)
        );

        OptimizationResult result = optimizer.optimize(projects, 50);

        assertEquals(30, result.totalCost());
        assertEquals(160, result.totalBenefit());

        assertEquals(
                List.of("P01", "P02"),
                result.selectedProjects()
                        .stream()
                        .map(Project::id)
                        .toList()
        );
    }

    @Test
    void demonstratesGreedyDoesNotAlwaysFindOptimalSolution() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 60),
                new Project("B", "Project B", 20, 100),
                new Project("C", "Project C", 30, 120)
        );

        OptimizationResult greedyResult =
                new GreedyOptimizer().optimize(projects, 50);

        OptimizationResult bruteForceResult =
                new BruteForceOptimizer().optimize(projects, 50);

        assertEquals(160, greedyResult.totalBenefit());
        assertEquals(220, bruteForceResult.totalBenefit());

        assertTrue(
                greedyResult.totalBenefit()
                        < bruteForceResult.totalBenefit()
        );
    }

    @Test
    void returnsEmptyAllocationWhenProjectListIsEmpty() {

        OptimizationResult result =
                optimizer.optimize(List.of(), 100);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void returnsEmptyAllocationWhenNoProjectFitsBudget() {

        List<Project> projects = List.of(
                new Project("P01", "Project A", 100, 200),
                new Project("P02", "Project B", 150, 300)
        );

        OptimizationResult result = optimizer.optimize(projects, 50);

        assertTrue(result.selectedProjects().isEmpty());
        assertEquals(0, result.totalCost());
        assertEquals(0, result.totalBenefit());
    }

    @Test
    void rejectsNegativeBudget() {

        List<Project> projects = List.of(
                new Project("P01", "Project A", 10, 50)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> optimizer.optimize(projects, -10)
        );
    }

    @Test
    void rejectsDuplicateProjectIds() {

        List<Project> projects = List.of(
                new Project("P01", "Project A", 10, 50),
                new Project("P01", "Project B", 20, 80)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> optimizer.optimize(projects, 100)
        );
    }

    @Test
    void doesNotModifyOriginalProjectList() {

        List<Project> projects = new ArrayList<>(Arrays.asList(
                new Project("P03", "Project C", 30, 120),
                new Project("P01", "Project A", 10, 60),
                new Project("P02", "Project B", 20, 100)
        ));

        List<Project> originalOrder = new ArrayList<>(projects);

        optimizer.optimize(projects, 50);

        assertEquals(originalOrder, projects);
    }

    @Test
    void prefersHigherBenefitWhenRatiosAreEqual() {

        List<Project> projects = List.of(
                new Project("P01", "Project A", 10, 20),
                new Project("P02", "Project B", 20, 40)
        );

        OptimizationResult result = optimizer.optimize(projects, 20);

        assertEquals(40, result.totalBenefit());
        assertEquals(20, result.totalCost());

        assertEquals("P02", result.selectedProjects().get(0).id());
    }
}
