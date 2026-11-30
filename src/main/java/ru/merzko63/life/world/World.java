package ru.merzko63.life.world;

import ru.merzko63.life.Box;
import ru.merzko63.life.Cell;
import ru.merzko63.life.utils.StatusUtil;

import java.awt.Color;
import java.io.*;

public class World {
    public enum EdgeMode { FIXED, TORUS, INFINITE }

    private final EdgeMode mode;
    private int width, height;
    private Box[][] boxes;

    public World(int width, int height, EdgeMode mode) {
        this.mode = mode;
        this.width = width;
        this.height = height;
        build();
    }

    public int getWidth()  { return width; }
    public int getHeight() { return height; }
    public EdgeMode getMode() { return mode; }
    public Box[][] getBoxes() { return boxes; }

    public Box getBox(int c, int r) {
        if (c < 0 || r < 0 || c >= width || r >= height) return null;
        return boxes[c][r];
    }

    private void build() {
        boxes = new Box[width][height];
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                boxes[x][y] = new Box();
        rebuildNeighbours();
    }

    private void rebuildNeighbours() {
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                boxes[x][y].cell.near.clear();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Cell c = boxes[x][y].cell;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx == 0 && dy == 0) continue;
                        int nx = x + dx, ny = y + dy;
                        if (mode == EdgeMode.TORUS) {
                            nx = (nx + width) % width;
                            ny = (ny + height) % height;
                        }
                        if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;
                        c.addNear(boxes[nx][ny].cell);
                    }
                }
            }
        }
    }

    public void step() {
        if (mode == EdgeMode.INFINITE) expandIfNeeded();
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                boxes[x][y].cell.step1();
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                boxes[x][y].cell.step2();
    }

    private void expandIfNeeded() {
        boolean top = false, bottom = false, left = false, right = false;
        for (int x = 0; x < width; x++) {
            if (boxes[x][0].cell.status.isLive()) top = true;
            if (boxes[x][height - 1].cell.status.isLive()) bottom = true;
        }
        for (int y = 0; y < height; y++) {
            if (boxes[0][y].cell.status.isLive()) left = true;
            if (boxes[width - 1][y].cell.status.isLive()) right = true;
        }
        if (!top && !bottom && !left && !right) return;

        int newW = width + (left ? 1 : 0) + (right ? 1 : 0);
        int newH = height + (top ? 1 : 0) + (bottom ? 1 : 0);
        int offX = left ? 1 : 0;
        int offY = top ? 1 : 0;

        Box[][] old = boxes;
        int oldW = width, oldH = height;

        width = newW;
        height = newH;
        boxes = new Box[width][height];
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                boxes[x][y] = new Box();

        for (int x = 0; x < oldW; x++) {
            for (int y = 0; y < oldH; y++) {
                Cell src = old[x][y].cell;
                Cell dst = boxes[x + offX][y + offY].cell;
                dst.status = src.status;
                dst.owner  = src.owner;
                boxes[x + offX][y + offY].setColor();
            }
        }
        rebuildNeighbours();
    }

    public void save(File f) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(f)))) {
            out.writeInt(width);
            out.writeInt(height);
            out.writeByte(mode.ordinal());
            for (int x = 0; x < width; x++)
                for (int y = 0; y < height; y++) {
                    Cell c = boxes[x][y].cell;
                    out.writeByte(c.status.toByte());
                    out.writeBoolean(c.owner != null);
                    if (c.owner != null) out.writeInt(c.owner.getRGB());
                }
        }
    }

    public static World load(File f) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(f)))) {
            int w = in.readInt();
            int h = in.readInt();
            EdgeMode mode = EdgeMode.values()[in.readByte()];
            World world = new World(w, h, mode);
            for (int x = 0; x < w; x++)
                for (int y = 0; y < h; y++) {
                    Cell c = world.boxes[x][y].cell;
                    c.status = StatusUtil.fromByte(in.readByte());
                    if (in.readBoolean()) c.owner = new Color(in.readInt(), true);
                    world.boxes[x][y].setColor();
                }
            return world;
        }
    }
}