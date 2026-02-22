package net.haro0.hytale.hyunit.tests.assertions;

import com.hypixel.hytale.server.core.universe.world.World;

/**
 * JUnit-style assertion library for HyUnit tests.
 */
public class HyAssert {

    /**
     * Assert that a condition is true.
     */
    public static void assertTrue(boolean condition) {
        assertTrue(condition, "Expected true but was false");
    }

    /**
     * Assert that a condition is true with a custom message.
     */
    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that a condition is false.
     */
    public static void assertFalse(boolean condition) {
        assertFalse(condition, "Expected false but was true");
    }

    /**
     * Assert that a condition is false with a custom message.
     */
    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that two objects are equal.
     */
    public static void assertEquals(Object expected, Object actual) {
        assertEquals(expected, actual, "Expected <" + expected + "> but was <" + actual + ">");
    }

    /**
     * Assert that two objects are equal with a custom message.
     */
    public static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that two objects are not equal.
     */
    public static void assertNotEquals(Object unexpected, Object actual) {
        assertNotEquals(unexpected, actual, "Expected not equal to <" + unexpected + ">");
    }

    /**
     * Assert that two objects are not equal with a custom message.
     */
    public static void assertNotEquals(Object unexpected, Object actual, String message) {
        if (unexpected == null && actual == null) {
            throw new AssertionError(message);
        }
        if (unexpected != null && unexpected.equals(actual)) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that an object is null.
     */
    public static void assertNull(Object object) {
        assertNull(object, "Expected null but was <" + object + ">");
    }

    /**
     * Assert that an object is null with a custom message.
     */
    public static void assertNull(Object object, String message) {
        if (object != null) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that an object is not null.
     */
    public static void assertNotNull(Object object) {
        assertNotNull(object, "Expected non-null value");
    }

    /**
     * Assert that an object is not null with a custom message.
     */
    public static void assertNotNull(Object object, String message) {
        if (object == null) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that two objects are the same instance.
     */
    public static void assertSame(Object expected, Object actual) {
        assertSame(expected, actual, "Expected same instance");
    }

    /**
     * Assert that two objects are the same instance with a custom message.
     */
    public static void assertSame(Object expected, Object actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message);
        }
    }

    /**
     * Assert that two objects are not the same instance.
     */
    public static void assertNotSame(Object unexpected, Object actual) {
        assertNotSame(unexpected, actual, "Expected different instances");
    }

    /**
     * Assert that two objects are not the same instance with a custom message.
     */
    public static void assertNotSame(Object unexpected, Object actual, String message) {
        if (unexpected == actual) {
            throw new AssertionError(message);
        }
    }

    /**
     * Fail a test with a message.
     */
    public static void fail(String message) {
        throw new AssertionError(message);
    }

    /**
     * Fail a test.
     */
    public static void fail() {
        throw new AssertionError("Test failed");
    }

    // ============= Hytale-Specific Assertions =============

    /**
     * Assert that a world exists.
     */
    public static void assertWorldExists(World world) {
        assertWorldExists(world, "Expected world to exist");
    }

    /**
     * Assert that a world exists with a custom message.
     */
    public static void assertWorldExists(World world, String message) {
        assertNotNull(world, message);
    }

    /**
     * Assert that a block exists (is not air) at coordinates.
     */
    public static void assertBlockExists(World world, int x, int y, int z) {
        assertNotNull(world, "World cannot be null");

        com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk chunk =
            world.getChunk(com.hypixel.hytale.math.util.ChunkUtil.indexChunkFromBlock(x, z));

        if (chunk == null) {
            fail(String.format("Chunk at block position (%d, %d, %d) is not loaded", x, y, z));
        }

        int blockId = chunk.getBlock(x, y, z);
        assertTrue(blockId != 0, String.format("Expected block at (%d, %d, %d) but found air", x, y, z));
    }

    /**
     * Assert that a block at coordinates matches expected type.
     */
    public static void assertBlockAt(World world, int x, int y, int z, String expectedBlockType) {
        assertNotNull(world, "World cannot be null");
        assertNotNull(expectedBlockType, "Expected block type cannot be null");

        com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk chunk =
            world.getChunk(com.hypixel.hytale.math.util.ChunkUtil.indexChunkFromBlock(x, z));

        if (chunk == null) {
            fail(String.format("Chunk at block position (%d, %d, %d) is not loaded", x, y, z));
        }

        int blockId = chunk.getBlock(x, y, z);

        // Handle air block special case
        if ("air".equals(expectedBlockType) || "minecraft:air".equals(expectedBlockType)) {
            if (blockId != 0) {
                com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType blockType =
                    com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType.getAssetMap().getAsset(blockId);
                String actualType = blockType != null ? blockType.getId() : "unknown:" + blockId;
                fail(String.format("Expected air at (%d, %d, %d) but found %s", x, y, z, actualType));
            }
            return;
        }

        // Get actual block type
        com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType blockType =
            com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType.getAssetMap().getAsset(blockId);

        String actualType;
        if (blockType != null) {
            actualType = blockType.getId();
        } else if (blockId == 0) {
            actualType = "air";
        } else {
            actualType = "unknown:" + blockId;
        }

        // Check if types match
        if (!expectedBlockType.equals(actualType)) {
            fail(String.format("Expected block '%s' at (%d, %d, %d) but found '%s'",
                expectedBlockType, x, y, z, actualType));
        }
    }

    /**
     * Assert that a block at coordinates is air.
     */
    public static void assertBlockIsAir(World world, int x, int y, int z) {
        assertBlockAt(world, x, y, z, "air");
    }

    /**
     * Assert that a block at coordinates is NOT air.
     */
    public static void assertBlockNotAir(World world, int x, int y, int z) {
        assertNotNull(world, "World cannot be null");

        com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk chunk =
            world.getChunk(com.hypixel.hytale.math.util.ChunkUtil.indexChunkFromBlock(x, z));

        if (chunk == null) {
            fail(String.format("Chunk at block position (%d, %d, %d) is not loaded", x, y, z));
        }

        int blockId = chunk.getBlock(x, y, z);
        assertFalse(blockId == 0, String.format("Expected non-air block at (%d, %d, %d) but found air", x, y, z));
    }
}



