package com.errenx.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag your HUD modules anywhere on screen. */
public class HudEditorScreen extends Screen {
    private PvpHud.Module dragging;
    private double grabX, grabY;

    public HudEditorScreen() {
        super(Text.literal("Errenx HUD editor"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // no blur, so you can see the game and your HUD
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int accent = 0xFF000000 | ErrenxClient.config.light();
        for (PvpHud.Module module : PvpHud.Module.values()) {
            int[] b = PvpHud.bounds(module, width, height);
            context.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], module == dragging ? 0x60FFFFFF : 0x30000000);
            context.drawStrokedRectangle(b[0], b[1], b[2], b[3], accent);
            context.drawTextWithShadow(textRenderer, module.label, b[0] + 3, b[1] + 3, accent);
        }
        context.drawCenteredTextWithShadow(textRenderer, "Drag the boxes, then press Esc", width / 2, height / 2 - 30, -1);
        context.fill(width / 2 - 50, height / 2 - 14, width / 2 + 50, height / 2 + 6, 0xE0121218);
        context.drawCenteredTextWithShadow(textRenderer, "Reset positions", width / 2, height / 2 - 8, -1);
    }

    @Override
    public boolean mouseClicked(Click event, boolean doubled) {
        if (event.button() != 0) return super.mouseClicked(event, doubled);
        double x = event.x(), y = event.y();
        if (Math.abs(x - width / 2.0) <= 50 && y >= height / 2.0 - 14 && y <= height / 2.0 + 6) {
            ErrenxClient.config.hud.clear();
            return true;
        }
        for (PvpHud.Module module : PvpHud.Module.values()) {
            int[] b = PvpHud.bounds(module, width, height);
            if (x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3]) {
                dragging = module;
                grabX = x - b[0];
                grabY = y - b[1];
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(Click event, double offsetX, double offsetY) {
        if (dragging == null) return super.mouseDragged(event, offsetX, offsetY);
        PvpHud.move(dragging, (int) (event.x() - grabX), (int) (event.y() - grabY), width, height);
        return true;
    }

    @Override
    public boolean mouseReleased(Click event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        ErrenxClient.config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
