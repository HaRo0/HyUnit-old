package net.haro0.hytale.hyunit.tests.context;

import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import lombok.Getter;

/**
 * A wrapper around a World that restricts block access to a specific bounding box
 * with relative coordinates. All coordinates passed to this class are relative (0-based)
 * and are automatically translated to absolute world coordinates.
 *
 * <p>This class extends World to provide a bounded view of the underlying world,
 * while maintaining bounds checking and coordinate transformation.
 *
 * <p>Example: If bounds start at world position (500, 64, 300):
 * <ul>
 *   <li>Calling {@code getBlock(0, 0, 0)} accesses world position (500, 64, 300)</li>
 *   <li>Calling {@code setBlock(5, 10, 5, ...)} modifies world position (505, 74, 305)</li>
 * </ul>
 */
@Getter
public class WorldWrapper {

    private final World world;
    private final Bounds bounds;

    public WorldWrapper(World world, Bounds bounds) {

        if (world == null) {
            throw new IllegalArgumentException("World cannot be null");
        }

        this.world = world;
        this.bounds = bounds;
    }

    public Transform getPosition(int x, int y, int z) {
        return new Transform(toAbsoluteX(x), toAbsoluteY(y), toAbsoluteZ(z));
    }

    /**
     * Convert relative X coordinate to absolute world X coordinate.
     */
    private int toAbsoluteX(int relativeX) {
        return bounds.getMinX() + relativeX;
    }

    /**
     * Convert relative Y coordinate to absolute world Y coordinate.
     */
    private int toAbsoluteY(int relativeY) {
        return bounds.getMinY() + relativeY;
    }

    /**
     * Convert relative Z coordinate to absolute world Z coordinate.
     */
    private int toAbsoluteZ(int relativeZ) {
        return bounds.getMinZ() + relativeZ;
    }

    /**
     * Check if relative coordinates are within bounds.
     */
    public boolean isInBounds(int relativeX, int relativeY, int relativeZ) {
        return relativeX >= 0 && relativeX < bounds.getSizeX()
            && relativeY >= 0 && relativeY < bounds.getSizeY()
            && relativeZ >= 0 && relativeZ < bounds.getSizeZ();
    }

    /**
     * Validate relative coordinates are in bounds, throw exception if not.
     */
    private void validateBounds(int relativeX, int relativeY, int relativeZ) {
        if (!isInBounds(relativeX, relativeY, relativeZ)) {
            int absX = toAbsoluteX(relativeX);
            int absY = toAbsoluteY(relativeY);
            int absZ = toAbsoluteZ(relativeZ);
            throw new IllegalArgumentException(
                String.format("Relative coordinates (%d, %d, %d) [absolute: (%d, %d, %d)] are outside test bounds %s",
                    relativeX, relativeY, relativeZ, absX, absY, absZ,
                    bounds)
            );
        }
    }

    /**
     * Get block at relative coordinates.
     */
    public int getBlock(int relativeX, int relativeY, int relativeZ) {
        validateBounds(relativeX, relativeY, relativeZ);
        int absX = toAbsoluteX(relativeX);
        int absY = toAbsoluteY(relativeY);
        int absZ = toAbsoluteZ(relativeZ);
        WorldChunk chunk = world.getChunk(com.hypixel.hytale.math.util.ChunkUtil.indexChunkFromBlock(absX, absZ));
        return chunk != null ? chunk.getBlock(absX, absY, absZ) : 0;
    }

    /**
     * Get block at relative Vector3i position.
     */
    public int getBlock(Vector3i pos) {
        return getBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Set block at relative coordinates.
     */
    public boolean setBlock(int relativeX, int relativeY, int relativeZ, int id, BlockType blockType, int rotation, int filler, int settings) {
        validateBounds(relativeX, relativeY, relativeZ);
        int absX = toAbsoluteX(relativeX);
        int absY = toAbsoluteY(relativeY);
        int absZ = toAbsoluteZ(relativeZ);
        WorldChunk chunk = world.getChunk(com.hypixel.hytale.math.util.ChunkUtil.indexChunkFromBlock(absX, absZ));
        return chunk != null && chunk.setBlock(absX, absY, absZ, id, blockType, rotation, filler, settings);
    }

    /**
     * Get the block type name at the specified relative coordinates.
     */
    public String getBlockTypeName(int relativeX, int relativeY, int relativeZ) {
        validateBounds(relativeX, relativeY, relativeZ);
        int blockId = getBlock(relativeX, relativeY, relativeZ);
        if (blockId == 0) {
            return "air";
        }
        BlockType blockType = BlockType.getAssetMap().getAsset(blockId);
        return blockType != null ? blockType.getId() : null;
    }

    /**
     * Check if a block at relative coordinates matches the expected type.
     */
    public boolean isBlockType(int relativeX, int relativeY, int relativeZ, String expectedType) {
        String actualType = getBlockTypeName(relativeX, relativeY, relativeZ);
        return expectedType != null && expectedType.equals(actualType);
    }

    @Override
    public String toString() {
        return String.format("WorldWrapper[delegateWorld=%s, bounds=%s]",
            world.getName(), bounds);
    }
}





