
package com.optiplan.algorithm;

import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import com.optiplan.validation.ProjectValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Produces a project allocation by prioritising projects
 * with the highest benefit-to-cost ratio.
 *
 * This algorithm is efficient but does not guarantee
 * an optimal solution for the 0/1 Knapsack problem.
 */
public final class GreedyOptimizer implements OptimizationAlgorithm {

    @Override
    public OptimizationResult optimize(List<Project> projects, int budget) {

        long startTime = System.nanoTime();

        ProjectValidator.validate(projects, budget);

        List<Project> sortedProjects = new ArrayList<>(projects);

        sortedProjects.sort((first, second) -> {

            long firstCrossProduct =
                    (long) first.benefit() * second.cost();

            long secondCrossProduct =
                    (long) second.benefit() * first.cost();

            int ratioComparison = Long.compare(
                    secondCrossProduct,
                    firstCrossProduct
            );

            if (ratioComparison != 0) {
                return ratioComparison;
            }

            int benefitComparison = Integer.compare(
                    second.benefit(),
                    first.benefit()
            );

            if (benefitComparison != 0) {
                return benefitComparison;
            }

            int costComparison = Integer.compare(
                    first.cost(),
                    second.cost()
            );

            if (costComparison != 0) {
                return costComparison;
            }

            return first.id().compareTo(second.id());
        });

        List<Project> selectedProjects = new ArrayList<>();

        int totalCost = 0;
        int totalBenefit = 0;

        for (Project project : sortedProjects) {

            int remainingBudget = budget - totalCost;

            if (project.cost() <= remainingBudget) {

                selectedProjects.add(project);

                totalCost += project.cost();

                totalBenefit = Math.addExact(
                        totalBenefit,
                        project.benefit()
                );
            }
        }

        long executionTime = System.nanoTime() - startTime;

        return new OptimizationResult(
                "Greedy",
                selectedProjects,
                totalCost,
                totalBenefit,
                executionTime
        );
    }
}
