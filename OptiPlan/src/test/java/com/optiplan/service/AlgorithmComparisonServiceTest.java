
package com.optiplan.service;

import com.optiplan.model.AlgorithmComparisonReport;
import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlgorithmComparisonServiceTest {

    private final AlgorithmComparisonService comparisonService =
            new AlgorithmComparisonService();

    @Test
    void runsAllOptimizationAlgorithms() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 60),
                new Project("B", "Project B", 20, 100),
                new Project("C", "Project C", 30, 120)
        );

        AlgorithmComparisonReport report =
                comparisonService.compare(projects, 50);

        assertEquals(3, report.results().size());
    }

    @Test
    void exactAlgorithmsProduceSameOptimalBenefit() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 60),
                new Project("B", "Project B", 20, 100),
                new Project("C", "Project C", 30, 120)
        );

        AlgorithmComparisonReport report =
                comparisonService.compare(projects, 50);

        OptimizationResult bruteForce = report.results().get(0);
        OptimizationResult dynamicProgramming = report.results().get(2);

        assertEquals(
                bruteForce.totalBenefit(),
                dynamicProgramming.totalBenefit()
        );

        assertEquals(220, report.optimalBenefit());
    }

    @Test
    void calculatesCorrectGreedyOptimalityGap() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 60),
                new Project("B", "Project B", 20, 100),
                new Project("C", "Project C", 30, 120)
        );

        AlgorithmComparisonReport report =
                comparisonService.compare(projects, 50);

        OptimizationResult greedyResult = report.results().get(1);

        double gap = report.calculateOptimalityGap(greedyResult);

        assertEquals(27.2727, gap, 0.001);
    }

    @Test
    void exactAlgorithmsHaveZeroOptimalityGap() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 60),
                new Project("B", "Project B", 20, 100),
                new Project("C", "Project C", 30, 120)
        );

        AlgorithmComparisonReport report =
                comparisonService.compare(projects, 50);

        OptimizationResult bruteForce = report.results().get(0);
        OptimizationResult dynamicProgramming = report.results().get(2);

        assertEquals(
                0.0,
                report.calculateOptimalityGap(bruteForce),
                0.001
        );

        assertEquals(
                0.0,
                report.calculateOptimalityGap(dynamicProgramming),
                0.001
        );
    }

    @Test
    void handlesEmptyProjectList() {

        AlgorithmComparisonReport report =
                comparisonService.compare(List.of(), 100);

        assertEquals(3, report.results().size());
        assertEquals(0, report.optimalBenefit());

        for (OptimizationResult result : report.results()) {
            assertTrue(result.selectedProjects().isEmpty());
            assertEquals(0, result.totalBenefit());
            assertEquals(0, result.totalCost());
        }
    }

    @Test
    void handlesZeroOptimalBenefit() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 0),
                new Project("B", "Project B", 20, 0)
        );

        AlgorithmComparisonReport report =
                comparisonService.compare(projects, 30);

        assertEquals(0, report.optimalBenefit());

        for (OptimizationResult result : report.results()) {
            assertEquals(0.0, report.calculateOptimalityGap(result));
        }
    }

    @Test
    void rejectsNegativeBudget() {

        List<Project> projects = List.of(
                new Project("A", "Project A", 10, 50)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> comparisonService.compare(projects, -10)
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
                () -> comparisonService.compare(projects, 100)
        );
    }
}
