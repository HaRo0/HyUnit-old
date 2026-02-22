package net.haro0.hytale.hyunit.examples;

import net.haro0.hytale.hyunit.tests.HyUnitTest;
import net.haro0.hytale.hyunit.tests.context.TestContext;
import net.haro0.hytale.hyunit.tests.lifecycle.AfterAll;
import net.haro0.hytale.hyunit.tests.lifecycle.AfterEach;
import net.haro0.hytale.hyunit.tests.lifecycle.BeforeAll;
import net.haro0.hytale.hyunit.tests.lifecycle.BeforeEach;

import static net.haro0.hytale.hyunit.tests.assertions.HyAssert.*;

/**
 * Example test class demonstrating HyUnit features.
 *
 * To register this test class with HyUnit:
 * TestRegistry.get().registerTestClasses(yourPlugin, ExampleTests.class);
 */
public class ExampleTests {

    @BeforeAll
    public void beforeAll() {
        System.out.println("Setting up test suite...");
    }

    @BeforeEach
    public void beforeEach(TestContext ctx) {
        System.out.println("Setting up test...");
    }

    @HyUnitTest(
        testName = "Simple Assertion Test",
        instanceName = "",
        generatorName = "",
        parallel = true
    )
    public void testSimpleAssertions() {
        // Basic assertions
        assertTrue(true, "This should pass");
        assertFalse(false, "This should also pass");
        assertEquals(5, 2 + 3, "Math should work");
        assertNotNull("Hello", "Strings exist");
    }

    @HyUnitTest(
        testName = "Test With Context",
        instanceName = "",
        generatorName = "",
        parallel = true
    )
    public void testWithContext(TestContext ctx) {
        // Access server through context
        assertNotNull(ctx.getServer(), "Server should be available");

        // Wait some ticks
        ctx.waitTicks(1);

        assertTrue(true, "Test completed");
    }

    @HyUnitTest(
        testName = "Test String Operations",
        instanceName = "",
        generatorName = "",
        parallel = true,
        iterations = 3
    )
    public void testStringOps() {
        String result = "Hello" + " " + "World";
        assertEquals("Hello World", result);
        assertTrue(result.contains("World"));
        assertFalse(result.isEmpty());
    }

    @HyUnitTest(
        testName = "Test That Should Fail",
        instanceName = "",
        generatorName = "",
        parallel = false
    )
    public void testFailingTest() {
        // Uncomment to see a failing test
        fail("This test is designed to fail");
    }

    @AfterEach
    public void afterEach(TestContext ctx) {
        // Cleanup after each test
        ctx.cleanup();
    }

    @AfterAll
    public void afterAll() {
        System.out.println("Cleaning up test suite...");
    }
}

