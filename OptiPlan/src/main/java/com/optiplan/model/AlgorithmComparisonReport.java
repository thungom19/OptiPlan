
package com.optiplan.model;

import java.util.List;

/**
 * Stores and compares the results produced by optimization algorithms.
 *
 * The report contains the results of multiple algorithms and
 * the maximum benefit achieved by an exact optimization algorithm.
 */
public record AlgorithmComparisonReport(
        List<OptimizationResult> results,
        int optimalBenefit
) {

    public AlgorithmComparisonReport {

        if (results == null) {
            throw new IllegalArgumentException(
                    "Comparison results must not be null."
            );
        }

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Comparison results must not be empty."
            );
        }

        if (optimalBenefit < 0) {
            throw new IllegalArgumentException(
                    "Optimal benefit must not be negative."
            );
        }

        results = List.copyOf(results);
    }

    /**
     * Calculates the percentage difference between an algorithm's
     * benefit and the known optimal benefit.
     *
     * @param result optimization result to evaluate
     * @return optimality gap as a percentage
     */
    public double calculateOptimalityGap(OptimizationResult result) {

        if (result == null) {
            throw new IllegalArgumentException(
                    "Optimization result must not be null."
            );
        }

        if (optimalBenefit == 0) {
            return 0.0;
        }

        return (
                (double) optimalBenefit - result.totalBenefit()
        ) / optimalBenefit * 100.0;
    }
}
