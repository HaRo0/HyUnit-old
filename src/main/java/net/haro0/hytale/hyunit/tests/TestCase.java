package net.haro0.hytale.hyunit.tests;

import net.haro0.hytale.hyunit.tests.context.TestContext;
import net.haro0.hytale.hyunit.tests.result.TestResult;

/**
 * Represents a single test case that can be executed.
 */
public interface TestCase {

    /**
     * Execute the test case.
     * @param context The test execution context
     * @return The result of the test execution
     */
    TestResult execute(TestContext context);

    /**
     * Get the name of this test.
     * @return The test name
     */
    String getName();

    String getInstanceName();

    /**
     * Get the plugin name that owns this test.
     * @return The plugin name
     */
    String getPluginName();

    /**
     * Get the annotation metadata for this test.
     * @return The HyUnitTest annotation
     */
    HyUnitTest getAnnotation();

    /**
     * Check if this test requires a new world instance.
     * @return true if test needs its own instance
     */
    default boolean requiresInstance() {
        return getAnnotation().instanceName() != null && !getAnnotation().instanceName().isEmpty();
    }

    /**
     * Check if this test can run in parallel.
     * @return true if test can run in parallel
     */
    default boolean isParallel() {
        return getAnnotation().parallel();
    }
}
