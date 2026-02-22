package net.haro0.hytale.hyunit.tests.runner;

import lombok.Getter;
import lombok.Setter;
import net.haro0.hytale.hyunit.tests.result.TestResult;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Contains the results of a test execution run.
 */
@Getter
public class TestExecutionReport {

    @Setter
    private long startTime;
    @Setter
    private long endTime;
    @Setter
    private int totalTests;

    private final List<TestResult> results = Collections.synchronizedList(new ArrayList<>());
    private final Map<String, TestResult> previousResults = new ConcurrentHashMap<>();

    public void addResult(TestResult result) {
        results.add(result);
    }

    public void clear() {
        // Save current results as previous
        for (TestResult result : results) {
            previousResults.put(result.getTestName(), result);
        }
        results.clear();
        totalTests = 0;
    }

    public TestResult getPreviousResult(String testName) {
        return previousResults.get(testName);
    }

    public int getPassedCount() {
        return (int) results.stream().filter(TestResult::isPassed).count();
    }

    public int getFailedCount() {
        return (int) results.stream().filter(TestResult::isFailed).count();
    }

    public long getTotalExecutionTime() {
        return endTime - startTime;
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("Test Execution Summary\n");
        sb.append("=".repeat(60)).append("\n");
        sb.append("Total Tests: ").append(totalTests).append("\n");
        sb.append("Passed: ").append(getPassedCount()).append("\n");
        sb.append("Failed: ").append(getFailedCount()).append("\n");
        sb.append("Execution Time: ").append(getTotalExecutionTime()).append("ms\n");
        sb.append("=".repeat(60)).append("\n");
        return sb.toString();
    }

    public String getDetailedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(getSummary()).append("\n");

        // Failed tests first
        List<TestResult> failedTests = results.stream()
            .filter(TestResult::isFailed)
            .toList();

        if (!failedTests.isEmpty()) {
            sb.append("\nFailed Tests:\n");
            sb.append("-".repeat(60)).append("\n");
            for (TestResult result : failedTests) {
                sb.append(result.getFormattedResult()).append("\n");
                if (result.getStackTrace() != null) {
                    sb.append(result.getStackTrace()).append("\n");
                }
                sb.append("\n");
            }
        }

        // Passed tests
        List<TestResult> passedTests = results.stream()
            .filter(TestResult::isPassed)
            .toList();

        if (!passedTests.isEmpty()) {
            sb.append("\nPassed Tests:\n");
            sb.append("-".repeat(60)).append("\n");
            for (TestResult result : passedTests) {
                sb.append(result.getFormattedResult()).append("\n");
            }
        }

        return sb.toString();
    }
}

