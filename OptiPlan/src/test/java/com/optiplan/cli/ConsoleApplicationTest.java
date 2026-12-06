
package com.optiplan.cli;

import com.optiplan.service.AlgorithmComparisonService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleApplicationTest {

    private String runApplication(String input) {
        ByteArrayInputStream inputStream =
                new ByteArrayInputStream(
                        input.getBytes(StandardCharsets.UTF_8)
                );

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Scanner scanner = new Scanner(inputStream);

        PrintStream output = new PrintStream(
                outputStream,
                true,
                StandardCharsets.UTF_8
        );

        ConsoleApplication application = new ConsoleApplication(
                scanner,
                output,
                new AlgorithmComparisonService()
        );

        application.run();

        return outputStream.toString(StandardCharsets.UTF_8);
    }

    @Test
    void shouldAcceptValidInputAndDisplayResults() {
        String input = """
                3
                50
                A
                Project A
                10
                60
                B
                Project B
                20
                100
                C
                Project C
                30
                120
                """;

        String output = runApplication(input);

        assertTrue(output.contains("OPTIPLAN RESOURCE ALLOCATOR"));
        assertTrue(output.contains("BRUTE FORCE"));
        assertTrue(output.contains("GREEDY"));
        assertTrue(output.contains("DYNAMIC PROGRAMMING"));
        assertTrue(output.contains("Optimal achievable benefit: 220"));
        assertTrue(output.contains("Thank you for using OptiPlan."));
    }

    @Test
    void shouldHandleInvalidNumericalInput() {
        String input = """
                abc
                1
                50
                A
                Project A
                10
                60
                """;

        String output = runApplication(input);

        assertTrue(output.contains(
                "Invalid input. Please enter a whole number."
        ));

        assertTrue(output.contains("Optimal achievable benefit: 60"));
    }

    @Test
    void shouldHandleEmptyProjectList() {
        String input = """
                0
                50
                """;

        String output = runApplication(input);

        assertTrue(output.contains("Available budget: R50"));
        assertTrue(output.contains("Optimal achievable benefit: 0"));
        assertTrue(output.contains("No projects selected."));
        assertTrue(output.contains("BRUTE FORCE"));
        assertTrue(output.contains("GREEDY"));
        assertTrue(output.contains("DYNAMIC PROGRAMMING"));
    }

    @Test
    void shouldRejectDuplicateProjectIds() {
        String input = """
                2
                100
                A
                Project A
                30
                60
                A
                Project B
                40
                80
                """;

        String output = runApplication(input);

        assertTrue(output.contains(
                "Input error: Duplicate project ID: A"
        ));

        assertTrue(output.contains("Thank you for using OptiPlan."));
    }

    @Test
    void shouldRetryWhenProjectCountIsOutsideAllowedRange() {
        String input = """
                25
                1
                50
                A
                Project A
                10
                60
                """;

        String output = runApplication(input);

        assertTrue(output.contains(
                "Please enter a value between 0 and 20."
        ));

        assertTrue(output.contains("Optimal achievable benefit: 60"));
    }

    @Test
    void shouldDisplayCorrectRemainingBudgetAndOptimalityGap() {
        String input = """
                3
                50
                A
                Project A
                10
                60
                B
                Project B
                20
                100
                C
                Project C
                30
                120
                """;

        String output = runApplication(input);
         
        assertTrue(output.contains("Remaining budget: R0"));
        assertTrue(output.contains("Remaining budget: R20"));
        assertTrue(output.contains("Optimality gap: 0.00%"));
        assertTrue(output.contains("Optimality gap: 27.27%"));
    }

    @Test
    void shouldRejectBlankProjectIdAndRequestAnotherValue() {
        String input = """
                1
                50

                A
                Project A
                10
                60
                """;

        String output = runApplication(input);

        assertTrue(output.contains(
                "Input cannot be empty. Please try again."
        ));

        assertTrue(output.contains("Optimal achievable benefit: 60"));
    }
}
