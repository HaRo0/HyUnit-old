package net.haro0.hytale.hyunit.tests.result;

import lombok.Data;

/**
 * Represents the result of a test execution.
 */
@Data
public class TestResult {

    private final String testName;
    private final String pluginName;
    private TestStatus status;
    private long executionTimeMs;
    private Throwable error;
    private String stackTrace;
    private String message;

    public TestResult(String testName, String pluginName) {
        this.testName = testName;
        this.pluginName = pluginName;
        this.status = TestStatus.SKIPPED;
    }

    public boolean isPassed() {
        return status == TestStatus.PASSED;
    }

    public boolean isFailed() {
        return status == TestStatus.FAILED || status == TestStatus.ERROR;
    }

    public String getFormattedResult() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(status).append("] ");
        sb.append(pluginName).append(" :: ").append(testName);
        sb.append(" (").append(executionTimeMs).append("ms)");

        if (error != null) {
            sb.append("\n  Error: ").append(error.getMessage());
        }

        if (message != null) {
            sb.append("\n  ").append(message);
        }

        return sb.toString();
    }
}

