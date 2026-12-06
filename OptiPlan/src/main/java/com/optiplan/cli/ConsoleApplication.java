
package com.optiplan.cli;

import com.optiplan.model.AlgorithmComparisonReport;
import com.optiplan.model.OptimizationResult;
import com.optiplan.model.Project;
import com.optiplan.service.AlgorithmComparisonService;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner; 
import java.util.Locale;

public final class ConsoleApplication {

    private static final int MAX_PROJECTS = 20;
    private static final int MAX_BUDGET = 1_000_000;

    private final Scanner scanner;
    private final PrintStream output;
    private final AlgorithmComparisonService comparisonService;

    public ConsoleApplication() {
        this(
                new Scanner(System.in),
                System.out,
                new AlgorithmComparisonService()
        );
    }

    public ConsoleApplication(
            Scanner scanner,
            PrintStream output,
            AlgorithmComparisonService comparisonService
    ) {
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner must not be null."
            );
        }

        if (output == null) {
            throw new IllegalArgumentException(
                    "Output stream must not be null."
            );
        }

        if (comparisonService == null) {
            throw new IllegalArgumentException(
                    "Comparison service must not be null."
            );
        }

        this.scanner = scanner;
        this.output = output;
        this.comparisonService = comparisonService;
    }

    public void run() {
        displayWelcomeMessage();

        try {
            int projectCount = readInteger(
                    "Enter the number of projects (0-"
                            + MAX_PROJECTS + "): ",
                    0,
                    MAX_PROJECTS
            );

            int budget = readInteger(
                    "Enter the available budget (R0-R"
                            + MAX_BUDGET + "): ",
                    0,
                    MAX_BUDGET
            );

            List<Project> projects = collectProjects(projectCount);

            displayResults(projects, budget);

        } catch (IllegalArgumentException exception) {
            output.println();
            output.println("Input error: " + exception.getMessage());
        }

        output.println();
        output.println("Thank you for using OptiPlan.");
    }

    private void displayWelcomeMessage() {
        output.println("========================================");
        output.println("       OPTIPLAN RESOURCE ALLOCATOR");
        output.println("========================================");
        output.println();
        output.println(
                "Find the best combination of projects "
                        + "within your available budget."
        );
        output.println();
    }

    private List<Project> collectProjects(int projectCount) {
        List<Project> projects = new ArrayList<>();

        output.println();
        output.println("Enter Project Details");
        output.println("----------------------------------------");

        for (int i = 1; i <= projectCount; i++) {
            output.println();
            output.println("Project " + i);

            String id = readNonBlank("Project ID: ");
            String name = readNonBlank("Project name: ");

            int cost = readInteger(
                    "Project cost (R1-R"
                            + Integer.MAX_VALUE + "): ",
                    1,
                    Integer.MAX_VALUE
            );

            int benefit = readInteger(
                    "Project benefit (0 or greater): ",
                    0,
                    Integer.MAX_VALUE
            );

            projects.add(new Project(id, name, cost, benefit));
        }

        return projects;
    }

    private String readNonBlank(String prompt) {
        while (true) {
            output.print(prompt);

            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            output.println(
                    "Input cannot be empty. Please try again."
            );
        }
    }

    private int readInteger(
            String prompt,
            int minimum,
            int maximum
    ) {
        while (true) {
            output.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value < minimum || value > maximum) {
                    output.println(
                            "Please enter a value between "
                                    + minimum + " and " + maximum + "."
                    );
                    continue;
                }

                return value;

            } catch (NumberFormatException exception) {
                output.println(
                        "Invalid input. Please enter a whole number."
                );
            }
        }
    }

    private void displayResults(
            List<Project> projects,
            int budget
    ) {
        AlgorithmComparisonReport report =
                comparisonService.compare(projects, budget);

        output.println();
        output.println("========================================");
        output.println("          OPTIMIZATION RESULTS");
        output.println("========================================");

        output.println("Available budget: R" + budget);
        output.println(
                "Optimal achievable benefit: "
                        + report.optimalBenefit()
        );

        output.println();

        for (OptimizationResult result : report.results()) {
            displayAlgorithmResult(report, result, budget);
        }
    }

    private void displayAlgorithmResult(
            AlgorithmComparisonReport report,
            OptimizationResult result,
            int budget
    ) {
        output.println("----------------------------------------");
        output.println(result.algorithmName().toUpperCase());
        output.println("----------------------------------------");

        output.println("Selected projects:");

        if (result.selectedProjects().isEmpty()) {
            output.println("  No projects selected.");
        } else {
            for (Project project : result.selectedProjects()) {
                output.println(
                        "  " + project.id()
                                + " - " + project.name()
                                + " | Cost: R" + project.cost()
                                + " | Benefit: " + project.benefit()
                );
            }
        }

        output.println();
        output.println("Total cost: R" + result.totalCost());
        output.println("Total benefit: " + result.totalBenefit());
        output.println(
                "Remaining budget: R"
                        + (budget - result.totalCost())
        );

      output.printf(
        Locale.ROOT,
        "Optimality gap: %.2f%%%n",
        report.calculateOptimalityGap(result)
);

        output.printf(
                "Execution time: %d ns%n",
                result.executionTimeNanos()
        );

        output.println();
    }
}
