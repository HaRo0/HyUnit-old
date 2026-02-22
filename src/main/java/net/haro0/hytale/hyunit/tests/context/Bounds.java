package net.haro0.hytale.hyunit.tests.context;

import lombok.AllArgsConstructor;
import lombok.Getter;

public class Bounds {
    private final int x1;
    private final int y1;
    private final int z1;
    private final int x2;
    private final int y2;
    private final int z2;
    @Getter
    private final int sizeX;
    @Getter
    private final int sizeY;
    @Getter
    private final int sizeZ;

    public Bounds(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.x1 = Math.min(x1,x2);
        this.y1 = Math.min(y1,y2);
        this.z1 = Math.min(z1,z2);
        this.x2 = Math.max(x1,x2);
        this.y2 = Math.max(y1,y2);
        this.z2 = Math.max(z1,z2);
        sizeX = this.x2 - this.x1 + 1;
        sizeY = this.y2 - this.y1 + 1;
        sizeZ = this.z2 - this.z1 + 1;
    }

    public int getMinX() {
        return x1;
    }
    public int getMinY() {
        return y1;
    }
    public int getMinZ() {
        return z1;
    }
    public int getMaxX() {
        return x2;
    }
    public int getMaxY() {
        return y2;
    }
    public int getMaxZ() {
        return z2;
    }

    @Override
    public String toString() {
        return String.format("Bounds[min=(%d,%d,%d), max=(%d,%d,%d), size=%dx%dx%d]",
                x1, y1, z1, x2, y2, z2, sizeX, sizeY, sizeZ);
    }
}
