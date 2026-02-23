package net.haro0.hytale.hyunit.util;

import com.hypixel.hytale.server.core.universe.world.World;
import lombok.NoArgsConstructor;
import net.haro0.hytale.hyunit.tests.context.TickContext;

import java.lang.reflect.Method;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public final class WorldUtils {
    private final static Method pausedSetMethod;
    private final static Method pausedGetMethod;
    private final static Method tickSetMethod;
    private final static Method tickGetMethod;
    private final static Method getContextMethod;
    private final static Method setContextMethod;
    static {
        try {
            Class<?> worldClass = World.class;
            pausedSetMethod = worldClass.getDeclaredMethod("setIgnorePause", boolean.class);
            pausedGetMethod = worldClass.getDeclaredMethod("getIgnorePause");
            tickSetMethod = worldClass.getDeclaredMethod("hyunitSetTickEnabled", boolean.class);
            tickGetMethod = worldClass.getDeclaredMethod("hyunitIsTickEnabled");
            getContextMethod = worldClass.getDeclaredMethod("getHyunitTickContext");
            setContextMethod = worldClass.getDeclaredMethod("setHyunitTickContext", TickContext.class);
            pausedSetMethod.setAccessible(true);
            pausedGetMethod.setAccessible(true);
            tickSetMethod.setAccessible(true);
            tickGetMethod.setAccessible(true);
            getContextMethod.setAccessible(true);
            setContextMethod.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    public static void allowPause(World world, boolean allow) {
        try {
            pausedSetMethod.invoke(world, !allow);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isPauseAllowed(World world) {
        try {
            return !(boolean) pausedGetMethod.invoke(world);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void allowTick(World world, boolean allow) {
        try {
            tickSetMethod.invoke(world, allow);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isTickAllowed(World world) {
        try {
            return (boolean) tickGetMethod.invoke(world);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static TickContext getTickContext(World world) {
        try {
            return (TickContext) getContextMethod.invoke(world);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void setTickContext(World world, TickContext context) {
        try {
            setContextMethod.invoke(world, context);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
