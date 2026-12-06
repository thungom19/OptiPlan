
package com.optiplan.service;

import com.optiplan.algorithm.BruteForceOptimizer;
import com.optiplan.algorithm.DynamicProgrammingOptimizer;
import com.optiplan.algorithm.GreedyOptimizer;

import com.optiplan.model.AlgorithmComparisonReport;
import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project; 
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Coordinates multiple optimization algorithms and
 * produces a combined comparison report.
 *
 * The service executes Brute Force, Greedy and Dynamic
 * Programming using the same projects and budget.
 */ 
@Service
public final class AlgorithmComparisonService {

    private final BruteForceOptimizer bruteForceOptimizer;
    private final GreedyOptimizer greedyOptimizer;
    private final DynamicProgrammingOptimizer dynamicProgrammingOptimizer;

    /**
     * Initializes the optimization algorithms.
     */
    public AlgorithmComparisonService() {

        this.bruteForceOptimizer = new BruteForceOptimizer();

        this.greedyOptimizer = new GreedyOptimizer();

        this.dynamicProgrammingOptimizer =
                new DynamicProgrammingOptimizer();
    }

    /**
     * Executes all optimization algorithms and compares
     * their results.
     *
     * @param projects available project proposals
     * @param budget available financial budget
     * @return comparison report containing all algorithm results
     */
    public AlgorithmComparisonReport compare(
            List<Project> projects,
            int budget
    ) {

        // Execute Brute Force.
        OptimizationResult bruteForceResult =
                bruteForceOptimizer.optimize(projects, budget);

        // Execute Greedy.
        OptimizationResult greedyResult =
                greedyOptimizer.optimize(projects, budget);

        // Execute Dynamic Programming.
        OptimizationResult dynamicProgrammingResult =
                dynamicProgrammingOptimizer.optimize(projects, budget);

        // Verify that both exact algorithms agree.
        if (bruteForceResult.totalBenefit()
                != dynamicProgrammingResult.totalBenefit()) {

            throw new IllegalStateException(
                    "Brute Force and Dynamic Programming produced "
                            + "different optimal benefits."
            );
        }

        // Collect all results.
        List<OptimizationResult> results = List.of(
                bruteForceResult,
                greedyResult,
                dynamicProgrammingResult
        );

        // Dynamic Programming provides the reference
        // optimal benefit after verification.
        return new AlgorithmComparisonReport(
                results,
                dynamicProgrammingResult.totalBenefit()
        );
    }
}
