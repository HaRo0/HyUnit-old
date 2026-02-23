package net.haro0.hytale.hyunit.tests.context;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import lombok.Getter;
import net.haro0.hytale.hyunit.util.WorldUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class TestContext {

    private final World testWorld;
    private final Map<String,World> worldInstances;
    private final List<Object> cleanupTasks;

    public TestContext(World testWorld) {
        // Get the default world as the main world for this test context
        this.testWorld = testWorld;
        this.worldInstances = new ConcurrentHashMap<>();
        this.cleanupTasks = new ArrayList<>();
    }

    public void simulateTicks(World world, int tickCount, float tickDelta) {
        var ticking = WorldUtils.isTickAllowed(world);
        if(ticking) disableTicking(world);
        var tickContext = new TickContext(tickCount, tickDelta);
        var old = WorldUtils.getTickContext(world);
        if(old != null && !old.isComplete()) {
            throw new IllegalStateException("World is already ticking with an incomplete tick context");
        }
        WorldUtils.setTickContext(world, tickContext);
        while (!tickContext.isComplete()) {
            Thread.onSpinWait();
        }
        if(ticking) enableTicking(world);
    }

    public void disableTicking(World world) {
        WorldUtils.allowTick(world, false);
    }

    public void enableTicking(World world) {
        WorldUtils.allowTick(world, true);
    }

    public void disablePausing(World world) {
        WorldUtils.allowPause(world, false);
    }

    public void enablePausing(World world) {
        WorldUtils.allowPause(world, true);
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
     * Builder for world instance spawn parameters.
     */
    public class WorldInstanceBuilder {
        private String lookUpName;
        private String instanceName;
        private World baseWorld;
        private Transform returnPos;

        private WorldInstanceBuilder() {
            this.baseWorld = TestContext.this.testWorld;
            this.returnPos = new Transform(0, 0, 0);
        }

        public WorldInstanceBuilder lookUpName(String lookUpName) {
            this.lookUpName = lookUpName;
            return this;
        }

        public WorldInstanceBuilder instanceName(String instanceName) {
            this.instanceName = instanceName;
            return this;
        }

        public WorldInstanceBuilder baseWorld(World baseWorld) {
            this.baseWorld = baseWorld;
            return this;
        }

        public WorldInstanceBuilder returnPos(Transform returnPos) {
            this.returnPos = returnPos;
            return this;
        }

        public CompletableFuture<World> spawn() {
            String resolvedLookUpName = lookUpName != null ? lookUpName : instanceName;
            return InstancesPlugin.get()
                .spawnInstance(instanceName, resolvedLookUpName, baseWorld, returnPos)
                .thenApply(w -> {
                    WorldUtils.allowTick(w,false);
                    WorldUtils.allowPause(w,false);
                    TestContext.this.worldInstances.put(lookUpName != null ? lookUpName : w.getName(), w);
                    return w;
                });
        }
    }

    /**
     * Create a bounded world instance using a builder for spawn parameters.
     *
     * @return A new WorldInstanceBuilder
     */
    public WorldInstanceBuilder createWorldInstance() {
        return new WorldInstanceBuilder();
    }


    /**
     * Clear all world instances and remove them from tracking.
     */
    public void clearAllInstances() {
        for (World instance : worldInstances.values()) {
            if(instance == null) continue;
            WorldUtils.allowPause(instance,true);
            WorldUtils.allowTick(instance,true);
            instance.getWorldConfig().setDeleteOnRemove(true);
            Universe.get().removeWorld(instance.getName());
        }
        worldInstances.clear();
    }
}
