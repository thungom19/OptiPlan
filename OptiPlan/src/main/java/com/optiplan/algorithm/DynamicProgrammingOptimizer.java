
package com.optiplan.algorithm;

import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import com.optiplan.validation.ProjectValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Finds an optimal project allocation using Dynamic Programming.
 *
 * The algorithm stores solutions to smaller budget problems
 * and uses them to solve larger problems.
 */
public final class DynamicProgrammingOptimizer implements OptimizationAlgorithm {

    @Override
    public OptimizationResult optimize(List<Project> projects, int budget) {

        long startTime = System.nanoTime();

        ProjectValidator.validate(projects, budget);

        int numberOfProjects = projects.size();

        // dp[i][w] stores the maximum benefit obtainable
        // using the first i projects with a budget of w.
        int[][] dp = new int[numberOfProjects + 1][budget + 1];

        // Build the dynamic programming table.
        for (int i = 1; i <= numberOfProjects; i++) {

            Project currentProject = projects.get(i - 1);

            for (int w = 0; w <= budget; w++) {

                // Option 1: Exclude the current project.
                int excludeBenefit = dp[i - 1][w];

                // Exclusion is always possible.
                dp[i][w] = excludeBenefit;

                // Option 2: Include the current project,
                // provided that it fits within the budget.
                if (currentProject.cost() <= w) {

                    int remainingBudget =
                            w - currentProject.cost();

                    int includeBenefit = Math.addExact(
                            dp[i - 1][remainingBudget],
                            currentProject.benefit()
                    );

                    dp[i][w] = Math.max(
                            excludeBenefit,
                            includeBenefit
                    );
                }
            }
        }

        // Reconstruct the selected projects by tracing
        // backwards through the completed DP table.
        List<Project> selectedProjects = new ArrayList<>();

        int remainingBudget = budget;

        for (int i = numberOfProjects; i > 0; i--) {

            // If the value differs from the previous row,
            // the current project contributed to the solution.
            if (dp[i][remainingBudget] != dp[i - 1][remainingBudget]) {

                Project selectedProject = projects.get(i - 1);

                selectedProjects.add(selectedProject);

                remainingBudget -= selectedProject.cost();
            }
        }

        // Backtracking discovers projects in reverse order.
        // Restore their original input order.
        Collections.reverse(selectedProjects);

        int totalCost = selectedProjects.stream()
                .mapToInt(Project::cost)
                .sum();

        int totalBenefit = dp[numberOfProjects][budget];

        long executionTime = System.nanoTime() - startTime;

        return new OptimizationResult(
                "Dynamic Programming",
                selectedProjects,
                totalCost,
                totalBenefit,
                executionTime
        );
    }
}
