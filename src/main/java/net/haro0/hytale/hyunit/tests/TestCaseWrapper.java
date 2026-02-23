package net.haro0.hytale.hyunit.tests;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.haro0.hytale.hyunit.tests.context.TestContext;
import net.haro0.hytale.hyunit.tests.result.TestResult;
import net.haro0.hytale.hyunit.tests.result.TestStatus;

import java.lang.reflect.Method;

/**
 * Wraps a test method with its annotation metadata.
 */
@RequiredArgsConstructor
@Getter
public class TestCaseWrapper implements TestCase {

    private final Object instance;
    private final Method method;
    private final HyUnitTest annotation;
    private final String pluginName;

    public TestCaseWrapper(Object instance, Method method, HyUnitTest annotation) {
        this(instance, method, annotation, "Unknown");
    }

    @Override
    public TestResult execute(TestContext context) {
        long startTime = System.currentTimeMillis();
        TestResult result = new TestResult(getName(), getPluginName());

        try {
            // Make method accessible if needed
            method.setAccessible(true);

            // Check method parameters - support both parameterless and TestContext parameter
            if (method.getParameterCount() == 0) {
                method.invoke(instance);
            } else if (method.getParameterCount() == 1 &&
                       method.getParameterTypes()[0].isAssignableFrom(TestContext.class)) {
                method.invoke(instance, context);
            } else {
                throw new IllegalArgumentException(
                    "Test method must have no parameters or single TestContext parameter: " + method.getName()
                );
            }

            result.setStatus(TestStatus.PASSED);

        } catch (Throwable e) {
            result.setStatus(TestStatus.FAILED);

            // Unwrap InvocationTargetException to get actual test exception
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            result.setError(cause);
            result.setStackTrace(getStackTraceString(cause));
        } finally {
            long endTime = System.currentTimeMillis();
            result.setExecutionTimeMs(endTime - startTime);
        }

        return result;
    }

    @Override
    public String getName() {
        return annotation.testName().isEmpty() ? method.getName() : annotation.testName();
    }

    @Override
    public String getInstanceName() {
        return annotation.instanceName().isEmpty() ? "Default_Void" : annotation.instanceName();
    }

    private String getStackTraceString(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append(throwable.getClass().getName()).append(": ").append(throwable.getMessage()).append("\n");

        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
        }

        return sb.toString();
    }
}

