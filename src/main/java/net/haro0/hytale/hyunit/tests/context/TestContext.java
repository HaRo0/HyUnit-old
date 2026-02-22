package net.haro0.hytale.hyunit.tests.context;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Getter
public class TestContext {

    private final WorldWrapper testWorld;
    private final WorldTickController tickController;
    private final Map<String,World> worldInstances;
    private final List<Object> cleanupTasks;

    public TestContext(World testWorld, Bounds bounds) {
        // Get the default world as the main world for this test context
        this.testWorld = new WorldWrapper(testWorld,bounds);
        this.tickController = new WorldTickController(this.testWorld.getWorld());
        this.worldInstances = new ConcurrentHashMap<>();
        this.cleanupTasks = new ArrayList<>();
    }

    /**
     * Wait for a specified number of game ticks.
     * @param ticks Number of ticks to wait
     */
    public void waitTicks(int ticks) {
        if (ticks <= 0) return;

        try {
            // Simple sleep based on tick rate (50ms per tick = 20 TPS)
            Thread.sleep(ticks * 50L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Execute an async action and wait for completion.
     * @param action The action to execute
     * @param timeoutSeconds Timeout in seconds
     * @return true if completed successfully
     */
    public boolean await(Runnable action, long timeoutSeconds) {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            action.run();
            latch.countDown();
            return latch.await(timeoutSeconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Schedule cleanup task to run after test completes.
     * @param task The cleanup task
     */
    public void scheduleCleanup(Runnable task) {
        cleanupTasks.add(task);
    }

    /**
     * Execute all scheduled cleanup tasks and clean up all world instances.
     */
    public void cleanup() {
        clearAllInstances();

        // Run scheduled cleanup tasks
        for (Object task : cleanupTasks) {
            if (task instanceof Runnable) {
                try {
                    ((Runnable) task).run();
                } catch (Exception e) {
                    // Log but don't fail cleanup
                    System.err.println("Cleanup task failed: " + e.getMessage());
                }
            }
        }
        cleanupTasks.clear();
    }

    /**
     * Get a world by name.
     * @param worldName The world name
     * @return The world, or null if not found
     */
    public World getWorld(String worldName) {
        return worldInstances.get(worldName);
    }

    /**
     * Create a bounded world instance using the main world.
     * The instance is created, saved, and can be managed.
     *
     * @return A new WorldWrapper instance
     */
    public CompletableFuture<World> createWorldInstance(String instanceName) throws java.io.IOException {

        return createWorldInstance(instanceName,instanceName);
    }

    public CompletableFuture<World> createWorldInstance(String lookUpName,String instanceName){
        return InstancesPlugin.get().spawnInstance(instanceName, lookUpName, testWorld.getWorld(), testWorld.getPosition(0,0,0)).whenComplete((w,_) -> worldInstances.put(lookUpName,w));
    }

    /**
     * Clear all world instances and remove them from tracking.
     */
    public void clearAllInstances() {
        for (World instance : worldInstances.values()) {
            Universe.get().removeWorld(instance.getName());
        }
        worldInstances.clear();
    }
}
