package ru.merzko63.life.utils;

import java.awt.*;

public class ConfigUtil {
    public static final int CELL_SIZE = 10;
    public static final int DEFAULT_WIDTH = 60;
    public static final int DEFAULT_HEIGHT = 30;
    public static final int STEP_DELAY_MS = 120;

    public static final Color BOARD = Color.BLACK;
    public static final Color BACKGROUND = new Color(0x1A, 0x1A, 0x1A);
    public static final Color VIEWPORT = new Color(0x22, 0x22, 0x22);
    public static final Color DEFAULT_OWNER = Color.WHITE;
    public static final Color BORN_TINT = new Color(0xCC, 0xCC, 0xFF);
    public static final Color DIED_TINT = new Color(0x44, 0x44, 0x44);

    public static Color getColor(StatusUtil status, Color owner) {
        if (owner == null) owner = DEFAULT_OWNER;
        switch (status) {
            case NONE: return BOARD;
            case BORN: return blend(owner, BORN_TINT, 0.5f);
            case LIVE: return owner;
            case DIED: return blend(owner, DIED_TINT, 0.7f);
        }
        return BOARD;
    }

    private static Color blend(Color a, Color b, float t) {
        int r = (int) (a.getRed()   * (1 - t) + b.getRed()   * t);
        int g = (int) (a.getGreen() * (1 - t) + b.getGreen() * t);
        int bl = (int) (a.getBlue() * (1 - t) + b.getBlue() * t);
        return new Color(r, g, bl);
    }
}