
package com.optiplan.algorithm;

import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import com.optiplan.validation.ProjectValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds an optimal project allocation by examining
 * every feasible combination of projects.
 */
public final class BruteForceOptimizer implements OptimizationAlgorithm {

    @Override
    public OptimizationResult optimize(List<Project> projects, int budget) {

        long startTime = System.nanoTime();

        ProjectValidator.validate(projects, budget);

        BestAllocation best = new BestAllocation();

        explore(
                projects,
                budget,
                0,
                0,
                0,
                new ArrayList<>(),
                best
        );

        long executionTime = System.nanoTime() - startTime;

        return new OptimizationResult(
                "Brute Force",
                best.selectedProjects,
                best.totalCost,
                best.totalBenefit,
                executionTime
        );
    }

    /**
     * Recursively explores the inclusion and exclusion
     * of each project.
     */
    private void explore(
            List<Project> projects,
            int budget,
            int index,
            int currentCost,
            int currentBenefit,
            List<Project> selectedProjects,
            BestAllocation best
    ) {

        // Base case: every project has been considered.
        if (index == projects.size()) {

            updateBestAllocation(
                    selectedProjects,
                    currentCost,
                    currentBenefit,
                    best
            );

            return;
        }

        Project currentProject = projects.get(index);

        // Decision 1: Include the current project,
        // provided that it fits within the remaining budget.
        if (currentProject.cost() <= budget - currentCost) {

            selectedProjects.add(currentProject);

            explore(
                    projects,
                    budget,
                    index + 1,
                    currentCost + currentProject.cost(),
                    Math.addExact(currentBenefit, currentProject.benefit()),
                    selectedProjects,
                    best
            );

            // Backtrack: undo the inclusion decision.
            selectedProjects.remove(selectedProjects.size() - 1);
        }

        // Decision 2: Exclude the current project.
        explore(
                projects,
                budget,
                index + 1,
                currentCost,
                currentBenefit,
                selectedProjects,
                best
        );
    }

    /**
     * Updates the best allocation when a better
     * feasible combination has been found.
     */
    private void updateBestAllocation(
            List<Project> selectedProjects,
            int totalCost,
            int totalBenefit,
            BestAllocation best
    ) {

        boolean betterBenefit = totalBenefit > best.totalBenefit;

        boolean equalBenefitLowerCost =
                totalBenefit == best.totalBenefit
                        && totalCost < best.totalCost;

        boolean equalBenefitAndCostFewerProjects =
                totalBenefit == best.totalBenefit
                        && totalCost == best.totalCost
                        && selectedProjects.size() < best.selectedProjects.size();

        if (betterBenefit
                || equalBenefitLowerCost
                || equalBenefitAndCostFewerProjects) {

            best.selectedProjects = List.copyOf(selectedProjects);
            best.totalCost = totalCost;
            best.totalBenefit = totalBenefit;
        }
    }

    /**
     * Stores the best allocation found so far.
     */
    private static class BestAllocation {

        private List<Project> selectedProjects = List.of();

        private int totalCost = 0;

        private int totalBenefit = -1;
    }
}
