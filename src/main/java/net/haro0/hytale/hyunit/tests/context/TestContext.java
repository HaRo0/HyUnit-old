package net.haro0.hytale.hyunit.tests.context;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.world.World;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Provides test execution context and utilities.
 */
@Getter
public class TestContext {

    private final HytaleServer server;
    @Setter
    private World world;
    private final List<Object> cleanupTasks;

    public TestContext() {
        this(null);
    }

    public TestContext(HytaleServer server) {
        this.server = server;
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
     * Execute all scheduled cleanup tasks.
     */
    public void cleanup() {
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
        // Note: Implementation depends on Hytale API
        // You may need to adjust this based on actual API
        // Example: return server.getUniverse().getWorlds().stream()
        //     .filter(w -> w.getName().equals(worldName))
        //     .findFirst()
        //     .orElse(null);
        return world;
    }

    /**
     * Get the default world.
     * @return The default world
     */
    public World getDefaultWorld() {
        // Note: Implementation depends on Hytale API
        // You may need to adjust this based on actual API
        // Example: return server.getUniverse().getWorlds().stream()
        //     .findFirst()
        //     .orElse(null);
        return world;
    }
}




