package dev.kyotoao.ui;

import dev.kyotoao.Modules;
import net.minecraft.client.gui.DrawContext;

public final class Theme {
    public static final int TEXT = 0xFFF4F1FA, MUTED = 0xFFA59DBB, CARD = 0xD91B1628,
            CARD_HOVER = 0xE6272038, BORDER = 0xFF393049, OFF = 0xFF383344;
    public static final String[] COLOUR_NAMES = {"Violet", "Sakura", "Sky", "Mint", "Sunset", "Crimson"};
    private static final int[] COLOURS = {0xFFA03CF0, 0xFFF06AA8, 0xFF3C9CF0, 0xFF2FC79A, 0xFFF08A3C, 0xFFE0445C};

    public static int accent() {
        return COLOURS[(int) Modules.get("theme").get("Colour")];
    }

    public static int hudBackground() {
        int alpha = (int) (Modules.get("theme").get("HUD opacity") * 25.5);
        return (alpha << 24) | 0x120E1C;
    }

    public static void rounded(DrawContext ctx, int x, int y, int w, int h, int colour) {
        ctx.fill(x + 3, y, x + w - 3, y + 1, colour);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 3, colour);
        ctx.fill(x, y + 3, x + w, y + h - 3, colour);
        ctx.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, colour);
        ctx.fill(x + 3, y + h - 1, x + w - 3, y + h, colour);
    }

    public static void card(DrawContext ctx, int x, int y, int w, int h, boolean active, boolean hover) {
        rounded(ctx, x, y, w, h, active ? accent() : BORDER);
        rounded(ctx, x + 1, y + 1, w - 2, h - 2, 0xFF15111F);
        rounded(ctx, x + 1, y + 1, w - 2, h - 2, hover ? CARD_HOVER : CARD);
    }

    public static void toggle(DrawContext ctx, int x, int y, boolean on) {
        rounded(ctx, x, y, 22, 12, on ? accent() : OFF);
        rounded(ctx, on ? x + 12 : x + 2, y + 2, 8, 8, TEXT);
    }
}
