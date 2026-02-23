package net.haro0.hytale.hyunit.tests.examples;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.universe.Universe;
import lombok.SneakyThrows;
import net.haro0.hytale.hyunit.tests.HyUnitTest;
import net.haro0.hytale.hyunit.tests.assertions.HyAssert;
import net.haro0.hytale.hyunit.tests.context.TestContext;
import net.haro0.hytale.hyunit.tests.lifecycle.AfterEach;
import net.haro0.hytale.hyunit.tests.lifecycle.BeforeAll;
import net.haro0.hytale.hyunit.tests.lifecycle.BeforeEach;

import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public class ExampleTests {

    private int counter;

    @BeforeAll
    public void setupOnce() {
        counter = 0;
    }

    @BeforeEach
    public void setupEach(TestContext context) {
        HyAssert.assertNotNull(context, "TestContext should be provided to lifecycle methods");
        counter++;
    }

    @AfterEach
    public void tearDownEach() {
        counter = 0;
    }

    @HyUnitTest(
        testName = "simple-assertions"
    )
    public void simpleAssertions() {
        HyAssert.assertTrue(1 + 1 == 2, "Math should still work");
        HyAssert.assertNotEquals("left", "right");
    }

    @HyUnitTest(
        testName = "context-world-available"
    )
    public void contextWorldAvailable(TestContext context) {
        HyAssert.assertNotNull(context, "Context should be injected");
        HyAssert.assertWorldExists(context.getTestWorld(), "Default test world should exist");
    }

    @HyUnitTest(
        testName = "spawn-instance-builder"
    )
    public void spawnInstanceBuilder(TestContext context) {
        var instance = context.createWorldInstance()
            .instanceName("Default_Void")
            .lookUpName("example_instance")
            .spawn()
            .join();

        HyAssert.assertWorldExists(instance, "Spawned instance should exist");
    }

    @SneakyThrows
    @HyUnitTest(testName ="furnace-speed-test", parallel = false)
    public void furnaceSpeedTest(TestContext context) {

        var world = context.getTestWorld();
        world.setBlock(0,5,0, "Bench_Furnace");

        AtomicBoolean done = new AtomicBoolean(false);

        Universe.get().getPlayers().get(0).getReference().getStore().getExternalData().getWorld().execute(()-> {
            InstancesPlugin.teleportPlayerToInstance(Universe.get().getPlayers().get(0).getReference(),Universe.get().getPlayers().get(0).getReference().getStore(),world,new Transform(0,5,0));
            done.set(true);
        });
        while(!done.get()) {
            Thread.onSpinWait();
        }
        Thread.sleep(100000);
        context.disableTicking(world);
        context.simulateTicks(world,10000, world.getTickStepNanos()/1e9f);
        context.enableTicking(world);

    }
}
