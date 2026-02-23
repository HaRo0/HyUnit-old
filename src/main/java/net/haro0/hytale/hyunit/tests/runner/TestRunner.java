package net.haro0.hytale.hyunit.tests.runner;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.Universe;
import lombok.Getter;
import net.haro0.hytale.hyunit.tests.TestCase;
import net.haro0.hytale.hyunit.tests.TestCaseWrapper;
import net.haro0.hytale.hyunit.tests.context.TestContext;
import net.haro0.hytale.hyunit.tests.lifecycle.AfterAll;
import net.haro0.hytale.hyunit.tests.lifecycle.AfterEach;
import net.haro0.hytale.hyunit.tests.lifecycle.BeforeAll;
import net.haro0.hytale.hyunit.tests.lifecycle.BeforeEach;
import net.haro0.hytale.hyunit.tests.result.TestResult;
import net.haro0.hytale.hyunit.tests.result.TestStatus;
import net.haro0.hytale.hyunit.util.WorldUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Executes test cases and manages test lifecycle.
 */
public class TestRunner {

    private final HytaleServer server;
    @Getter
    private final TestExecutionReport report;
    private final ExecutorService executorService;

    public TestRunner() {
        this(null);
    }

    public TestRunner(HytaleServer server) {
        this.server = server;
        this.report = new TestExecutionReport();
        this.executorService = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors()
        );
    }

    /**
     * Run a collection of test cases.
     */
    public TestExecutionReport runTests(Collection<TestCase> tests, RunOptions options) {
        report.clear();
        report.setStartTime(System.currentTimeMillis());

        // Filter tests based on options
        List<TestCase> filteredTests = filterTests(tests, options);
        report.setTotalTests(filteredTests.size());

        // Group tests by instance (for lifecycle management)
        Map<Object, List<TestCase>> testsByInstance = groupTestsByInstance(filteredTests);

        // Run tests
        if (options.isSerial()) {
            runTestsSerially(testsByInstance);
        } else {
            runTestsInParallel(testsByInstance);
        }

        report.setEndTime(System.currentTimeMillis());
        return report;
    }

    private List<TestCase> filterTests(Collection<TestCase> tests, RunOptions options) {
        return tests.stream()
            .filter(test -> {
                // Filter by name
                if (options.getNameFilter() != null && !options.getNameFilter().isEmpty()) {
                    if (!test.getName().toLowerCase().contains(options.getNameFilter().toLowerCase())) {
                        return false;
                    }
                }

                // Filter by instance requirement
                if (options.isNoInstance() && test.requiresInstance()) {
                    return false;
                }

                // Filter by failed tests (if we have previous results)
                if (options.isOnlyFailed()) {
                    TestResult prevResult = report.getPreviousResult(test.getName());
                    return prevResult != null && prevResult.isFailed();
                }

                return true;
            })
            .collect(Collectors.toList());
    }

    private Map<Object, List<TestCase>> groupTestsByInstance(List<TestCase> tests) {
        Map<Object, List<TestCase>> grouped = new LinkedHashMap<>();

        for (TestCase test : tests) {
            Object instance = getTestInstance(test);
            grouped.computeIfAbsent(instance, k -> new ArrayList<>()).add(test);
        }

        return grouped;
    }

    private Object getTestInstance(TestCase test) {
        // Try to extract instance from TestCaseWrapper
        try {
            if(test instanceof TestCaseWrapper wrapper) {
                return wrapper.getInstance();
            }
        } catch (Exception e) {
        }
        return test;
    }

    private void runTestsSerially(Map<Object, List<TestCase>> testsByInstance) {
        for (Map.Entry<Object, List<TestCase>> entry : testsByInstance.entrySet()) {
            Object instance = entry.getKey();
            List<TestCase> instanceTests = entry.getValue();

            runLifecycleMethod(instance, BeforeAll.class);

            for (TestCase test : instanceTests) {
                runSingleTest(test, instance);
            }

            runLifecycleMethod(instance, AfterAll.class);
        }
    }

    private void runTestsInParallel(Map<Object, List<TestCase>> testsByInstance) {
        List<Future<?>> futures = new ArrayList<>();

        for (Map.Entry<Object, List<TestCase>> entry : testsByInstance.entrySet()) {
            Object instance = entry.getKey();
            List<TestCase> instanceTests = entry.getValue();

            // Run @BeforeAll synchronously
            runLifecycleMethod(instance, BeforeAll.class);

            // Submit parallel test executions
            List<TestCase> parallelTests = instanceTests.stream()
                .filter(TestCase::isParallel)
                .collect(Collectors.toList());

            List<TestCase> serialTests = instanceTests.stream()
                .filter(t -> !t.isParallel())
                .collect(Collectors.toList());

            // Run parallel tests
            for (TestCase test : parallelTests) {
                futures.add(executorService.submit(() -> runSingleTest(test, instance)));
            }

            // Wait for parallel tests to complete
            waitForFutures(futures);
            futures.clear();

            // Run serial tests
            for (TestCase test : serialTests) {
                runSingleTest(test, instance);
            }

            // Run @AfterAll synchronously
            runLifecycleMethod(instance, AfterAll.class);
        }
    }

    private void runSingleTest(TestCase test, Object instance) {
        var annotation = test.getAnnotation();
        var defaultWorld = com.hypixel.hytale.server.core.universe.Universe.get().getDefaultWorld();
        if (defaultWorld == null) {
            throw new IllegalStateException("No default world available for tests");
        }

        var testWorld = InstancesPlugin.get().spawnInstance(test.getInstanceName(),test.getName(),defaultWorld,new Transform(0,0,0)).join();
        WorldUtils.allowPause(testWorld,false);
        TestContext context = new TestContext(testWorld);

        try {
            // Run @BeforeEach
            runLifecycleMethod(instance, BeforeEach.class, context);

            // Run the test
            TestResult result = test.execute(context);
            report.addResult(result);

            // Run @AfterEach
            runLifecycleMethod(instance, AfterEach.class, context);

        } catch (Exception e) {
            TestResult result = new TestResult(test.getName(), test.getPluginName());
            result.setStatus(TestStatus.ERROR);
            result.setError(e);
            report.addResult(result);
        } finally {
            // Always cleanup
            context.cleanup();
            WorldUtils.allowPause(testWorld,true);
            WorldUtils.allowTick(testWorld,true);
            testWorld.getWorldConfig().setDeleteOnRemove(true);
            Universe.get().removeWorld(testWorld.getName());
        }
    }

    private void runLifecycleMethod(Object instance, Class<?  extends Annotation> annotationClass) {
        runLifecycleMethod(instance, annotationClass, null);
    }

    private void runLifecycleMethod(Object instance, Class<? extends Annotation> annotationClass, TestContext context) {
        if (instance == null) return;

        for (Method method : instance.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(annotationClass)) {
                try {
                    method.setAccessible(true);

                    if (method.getParameterCount() == 0) {
                        method.invoke(instance);
                    } else if (method.getParameterCount() == 1 && context != null) {
                        method.invoke(instance, context);
                    }
                } catch (Exception e) {
                    System.err.println("Lifecycle method failed: " + method.getName() + " - " + e.getMessage());
                }
            }
        }
    }

    private void waitForFutures(List<Future<?>> futures) {
        for (Future<?> future : futures) {
            try {
                future.get(60, TimeUnit.SECONDS); // 60 second timeout per test
            } catch (TimeoutException e) {
                future.cancel(true);
                System.err.println("Test timed out");
            } catch (Exception e) {
                System.err.println("Test execution error: " + e.getMessage());
            }
        }
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

