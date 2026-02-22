package net.haro0.hytale.hyunit.tests.context;

import com.hypixel.hytale.server.core.universe.world.World;

import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;

/**
 * Controls world ticking without modifying the World implementation.
 *
 * <p>Note: This does not fully stop the world thread, but it prevents game logic
 * from advancing by pausing and disabling ticking, and allows manual tick steps
 * via reflection on the world thread.
 */
public final class WorldTickController {
    private final World world;
    private final Method tickMethod;
    private volatile boolean autoTickPaused;

    public WorldTickController(World world) {
        if (world == null) {
            throw new IllegalArgumentException("World cannot be null");
        }
        this.world = world;
        this.tickMethod = resolveTickMethod(world);
    }

    /**
     * Pause automatic ticking by pausing and disabling ticking.
     * This prevents entity/chunk updates while keeping the thread alive.
     */
    public void pauseAutoTick() {
        world.setPaused(true);
        world.setTicking(false);
        autoTickPaused = true;
    }

    /**
     * Resume automatic ticking.
     */
    public void resumeAutoTick() {
        world.setTicking(true);
        world.setPaused(false);
        autoTickPaused = false;
    }

    /**
     * @return true if auto ticking is currently paused by this controller.
     */
    public boolean isAutoTickPaused() {
        return autoTickPaused;
    }

    /**
     * Perform manual tick steps on the world thread.
     *
     * @param ticks Number of ticks to run
     * @param dtSeconds Delta time in seconds for each tick (e.g., 1.0f / 30.0f)
     * @return Future that completes when ticks are executed
     */
    public CompletableFuture<Void> stepTicks(int ticks, float dtSeconds) {
        if (ticks <= 0) {
            return CompletableFuture.completedFuture(null);
        }
        CompletableFuture<Void> future = new CompletableFuture<>();

        world.execute(() -> {
            boolean prevPaused = world.isPaused();
            boolean prevTicking = world.isTicking();
            try {
                // Allow a single logical tick to run
                world.setPaused(false);
                world.setTicking(true);

                for (int i = 0; i < ticks; i++) {
                    invokeTick(dtSeconds);
                }

                future.complete(null);
            } catch (Throwable e) {
                future.completeExceptionally(e);
            } finally {
                // Restore previous state
                world.setTicking(prevTicking);
                world.setPaused(prevPaused);
            }
        });

        return future;
    }

    private void invokeTick(float dtSeconds) throws Exception {
        tickMethod.invoke(world, dtSeconds);
    }

    private static Method resolveTickMethod(World world) {
        try {
            Method method = world.getClass().getSuperclass().getDeclaredMethod("tick", float.class);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            try {
                Method method = world.getClass().getDeclaredMethod("tick", float.class);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ex) {
                throw new IllegalStateException("Unable to access World.tick(float) via reflection", ex);
            }
        }
    }
}

