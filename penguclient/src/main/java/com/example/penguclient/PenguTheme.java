package com.example.penguclient;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Colors + pixel-art penguin.
 * ACCENT is the "light calm red with more blue than red": a soft rose-lilac (R 181, G 138, B 208).
 * Tweak ACCENT to taste; everything else derives from it.
 */
public final class PenguTheme {
    public static final int ACCENT       = 0xFFB58AD0; // light calm red-violet (blue > red)
    public static final int ACCENT_SOFT  = 0x55B58AD0; // translucent row highlight
    public static final int PANEL        = 0xE61F1B33; // deep night-ice navy-violet
    public static final int TEXT         = 0xFFF3E8F8;
    public static final int TEXT_DIM     = 0xFFA89BB8;

    private static final int BODY   = 0xFF1C2433;
    private static final int BELLY  = 0xFFF4F1FA;
    private static final int BEAK   = 0xFFF2A65A;

    // K = body, W = belly/eyes, O = beak/feet, A = scarf (accent)
    private static final String[] PENGUIN = {
            "....KKKK....",
            "...KKKKKK...",
            "..KKWKKWKK..",
            "..KKKOOKKK..",
            ".AAAAAAAAAA.",
            "KKKWWWWWWKKK",
            "KKWWWWWWWWKK",
            "KKWWWWWWWWKK",
            "KKWWWWWWWWKK",
            ".KKWWWWWWKK.",
            ".KKKWWWWKKK.",
            "..KKKKKKKK..",
            "..OOO..OOO..",
            ".OOOO..OOOO.",
    };

    private PenguTheme() {}

    public static void drawPengu(GuiGraphics g, int x, int y, int scale) {
        for (int row = 0; row < PENGUIN.length; row++) {
            String line = PENGUIN[row];
            for (int col = 0; col < line.length(); col++) {
                int color;
                switch (line.charAt(col)) {
                    case 'K': color = BODY; break;
                    case 'W': color = BELLY; break;
                    case 'O': color = BEAK; break;
                    case 'A': color = ACCENT; break;
                    default: continue;
                }
                g.fill(x + col * scale, y + row * scale, x + (col + 1) * scale, y + (row + 1) * scale, color);
            }
        }
    }

    public static int penguinWidth(int scale) { return 12 * scale; }
    public static int penguinHeight(int scale) { return PENGUIN.length * scale; }

    /** 1px rectangle outline. */
    public static void outline(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y1 + 1, color);
        g.fill(x1, y2 - 1, x2, y2, color);
        g.fill(x1, y1, x1 + 1, y2, color);
        g.fill(x2 - 1, y1, x2, y2, color);
    }
}
