package net.haro0.hytale.hyunit.util;

import com.hypixel.hytale.server.core.universe.world.World;
import lombok.NoArgsConstructor;

import java.lang.reflect.Method;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public final class WorldUtils {
    private final static Method pausedMethod;
    private final static Method tickMethod;
    static {
        try {
            Class<?> worldClass = World.class;
            pausedMethod = worldClass.getDeclaredMethod("setIgnorePause", boolean.class);
            tickMethod = worldClass.getDeclaredMethod("hyunitSetTickEnabled", boolean.class);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    public static void allowPause(World world, boolean allow) {
        try {
            pausedMethod.invoke(world, !allow);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void allowTick(World world, boolean allow) {
        try {
            tickMethod.invoke(world, allow);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
