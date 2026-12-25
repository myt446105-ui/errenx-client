package dev.kyotoao.ui;

import dev.kyotoao.Config;
import dev.kyotoao.Hud;
import dev.kyotoao.Module;
import dev.kyotoao.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private Module dragging;
    private int grabX, grabY;

    public HudEditorScreen() {
        super(Text.literal("HUD editor"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag your HUD elements. Esc to finish.", width / 2, height / 2, Theme.MUTED);
        if (client.player == null) return;
        for (Module m : Modules.all()) {
            if (m.tab != Module.Tab.HUD || !m.enabled) continue;
            Hud.draw(ctx, client, m, true);
            ctx.drawStrokedRectangle(m.x - 1, m.y - 1, m.width + 2, m.height + 2, Theme.accent());
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : Modules.all()) {
            if (m.tab == Module.Tab.HUD && m.enabled && click.x() >= m.x && click.x() < m.x + m.width
                    && click.y() >= m.y && click.y() < m.y + m.height) {
                dragging = m;
                grabX = (int) click.x() - m.x;
                grabY = (int) click.y() - m.y;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return false;
        dragging.x = Math.max(0, Math.min(width - dragging.width, (int) click.x() - grabX));
        dragging.y = Math.max(0, Math.min(height - dragging.height, (int) click.y() - grabY));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return true;
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(new MenuScreen());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
