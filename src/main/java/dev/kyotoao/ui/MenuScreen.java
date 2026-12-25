package dev.kyotoao.ui;

import dev.kyotoao.Config;
import dev.kyotoao.Module;
import dev.kyotoao.Modules;
import dev.kyotoao.Stats;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Runnable left, Runnable right) {
        boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static Module.Tab tab = Module.Tab.RENDER;
    private final List<Hit> hits = new ArrayList<>();
    private String search = "";
    private Module editing;
    private int scroll, maxScroll;

    public MenuScreen() {
        super(Text.literal("KyotoAO"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xE0100B1C, 0xF0080610);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        ctx.drawTextWithShadow(textRenderer, "KyotoAO", 10, 10, Theme.accent());
        tabs(ctx, mouseX, mouseY);

        String title = tab.name().equals("HUD") ? "HUD" : tab.name().charAt(0) + tab.name().substring(1).toLowerCase();
        ctx.drawTextWithShadow(textRenderer, title, 20, 50, Theme.TEXT);
        String hint = search.isEmpty() ? "Type to search" : "Search: " + search;
        ctx.drawTextWithShadow(textRenderer, hint, width - 20 - textRenderer.getWidth(hint), 50, Theme.MUTED);

        int top = 66;
        if (editing != null) {
            settingsPanel(ctx, top);
        } else {
            int headerHits = hits.size();
            ctx.enableScissor(0, top, width, height - 16);
            int bottom = switch (tab) {
                case PROFILE -> profile(ctx, top - scroll);
                case CONFIGS -> configs(ctx, top - scroll);
                default -> cards(ctx, top - scroll, mouseX, mouseY);
            };
            ctx.disableScissor();
            maxScroll = Math.max(0, bottom + scroll - (height - 20));
            // Cards scrolled out of view must not be clickable.
            for (int i = hits.size() - 1; i >= headerHits; i--) {
                Hit h = hits.get(i);
                if (h.y + h.h <= top || h.y >= height - 16) hits.remove(i);
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Click to toggle · Right-click for settings · Esc to close",
                width / 2, height - 11, Theme.MUTED);
    }

    private void tabs(DrawContext ctx, int mouseX, int mouseY) {
        String[] labels = {"Profile", "Render", "HUD", "Cosmetics", "Client", "Configs"};
        int total = 0;
        for (String s : labels) total += textRenderer.getWidth(s) + 14;
        int x = Math.max(62, (width - total) / 2);
        for (int i = 0; i < labels.length; i++) {
            Module.Tab target = Module.Tab.values()[i];
            int w = textRenderer.getWidth(labels[i]) + 12;
            boolean active = target == tab && search.isEmpty();
            Theme.rounded(ctx, x, 24, w, 16, active ? Theme.accent() : Theme.CARD);
            ctx.drawTextWithShadow(textRenderer, labels[i], x + 6, 28, Theme.TEXT);
            hits.add(new Hit(x, 24, w, 16, () -> { tab = target; search = ""; editing = null; scroll = 0; }, null));
            x += w + 2;
        }
    }

    private int cards(DrawContext ctx, int top, int mouseX, int mouseY) {
        int columns = Math.max(2, Math.min(4, (width - 32) / 140));
        int cardW = (width - 32 - (columns - 1) * 6) / columns, cardH = 60;
        int i = 0;
        for (Module m : Modules.all()) {
            boolean show = search.isEmpty() ? m.tab == tab : m.name.toLowerCase().contains(search.toLowerCase());
            if (!show) continue;
            int x = 16 + (i % columns) * (cardW + 6);
            int y = top + (i / columns) * (cardH + 6);
            i++;
            boolean hover = mouseX >= x && mouseX < x + cardW && mouseY >= y && mouseY < y + cardH;
            boolean isTheme = m.id.equals("theme");
            Theme.card(ctx, x, y, cardW, cardH, m.enabled, hover);
            Theme.rounded(ctx, x + 7, y + 7, 20, 20, m.enabled ? Theme.accent() : Theme.OFF);
            ctx.drawItem(new ItemStack(m.icon), x + 9, y + 9);
            if (!isTheme) Theme.toggle(ctx, x + cardW - 29, y + 9, m.enabled);
            if (!m.settings.isEmpty()) ctx.drawTextWithShadow(textRenderer, "≡", x + cardW - 42, y + 11, Theme.MUTED);
            ctx.drawTextWithShadow(textRenderer, m.name, x + 7, y + 33, Theme.TEXT);
            String d = m.description;
            if (textRenderer.getWidth(d) > cardW - 14) d = textRenderer.trimToWidth(d, cardW - 22) + "...";
            ctx.drawTextWithShadow(textRenderer, d, x + 7, y + 45, Theme.MUTED);

            Runnable settings = m.settings.isEmpty() ? null : () -> editing = m;
            Runnable toggle = isTheme ? settings : () -> m.enabled = !m.enabled;
            hits.add(new Hit(x, y, cardW, cardH, toggle, settings));
            if (settings != null) hits.add(new Hit(x + cardW - 45, y + 7, 14, 16, settings, settings));
        }
        int bottom = top + ((i + columns - 1) / columns) * (cardH + 6);
        if (tab == Module.Tab.HUD && search.isEmpty()) {
            button(ctx, 16, bottom, 100, "Edit HUD layout", () -> client.setScreen(new HudEditorScreen()));
            bottom += 22;
        }
        return bottom;
    }

    private void settingsPanel(DrawContext ctx, int top) {
        int w = 220, x = (width - w) / 2;
        int h = 52 + editing.settings.size() * 22;
        Theme.card(ctx, x, top, w, h, true, false);
        ctx.drawTextWithShadow(textRenderer, editing.name, x + 10, top + 9, Theme.TEXT);
        int y = top + 24;
        for (Module.Setting s : editing.settings) {
            String value = s.name.equals("Colour") ? Theme.COLOUR_NAMES[(int) s.value] : String.valueOf((int) s.value);
            ctx.drawTextWithShadow(textRenderer, s.name, x + 10, y + 4, Theme.MUTED);
            button(ctx, x + w - 110, y, 16, "<", () -> s.nudge(-1));
            ctx.drawCenteredTextWithShadow(textRenderer, value, x + w - 59, y + 4, Theme.TEXT);
            button(ctx, x + w - 26, y, 16, ">", () -> s.nudge(1));
            y += 22;
        }
        button(ctx, x + 10, y + 4, 50, "Done", () -> { editing = null; Config.save(); });
    }

    private int profile(DrawContext ctx, int top) {
        Stats s = Stats.now;
        ctx.drawTextWithShadow(textRenderer, client.getSession().getUsername(), 16, top, Theme.accent());
        String[][] tiles = {
                {"Playtime", s.playTicks / 72000 + "h " + s.playTicks / 1200 % 60 + "m"},
                {"Distance", String.format("%.1f km", s.distance / 1000)},
                {"Blocks", String.valueOf(s.blocks)},
                {"Jumps", String.valueOf(s.jumps)}};
        int w = (width - 32 - 18) / 4;
        for (int i = 0; i < 4; i++) {
            int x = 16 + i * (w + 6);
            Theme.card(ctx, x, top + 14, w, 38, false, false);
            ctx.drawTextWithShadow(textRenderer, tiles[i][0], x + 7, top + 21, Theme.MUTED);
            ctx.drawTextWithShadow(textRenderer, tiles[i][1], x + 7, top + 36, Theme.TEXT);
        }
        int chartY = top + 58, chartH = 80;
        Theme.card(ctx, 16, chartY, width - 32, chartH, false, false);
        ctx.drawTextWithShadow(textRenderer, "Minutes played, last 7 days", 24, chartY + 7, Theme.TEXT);
        long max = 1;
        long[] minutes = new long[7];
        for (int i = 0; i < 7; i++) {
            minutes[i] = s.daily.getOrDefault(LocalDate.now().minusDays(6 - i).toString(), 0L) / 1200;
            max = Math.max(max, minutes[i]);
        }
        int slot = (width - 56) / 7;
        for (int i = 0; i < 7; i++) {
            int x = 28 + i * slot;
            int bar = (int) (minutes[i] * 40 / max);
            ctx.fill(x, chartY + 66 - bar, x + slot - 12, chartY + 67, Theme.accent());
            ctx.drawTextWithShadow(textRenderer, String.valueOf(minutes[i]), x, chartY + 56 - bar, Theme.MUTED);
            ctx.drawTextWithShadow(textRenderer, LocalDate.now().minusDays(6 - i).getDayOfWeek().name().substring(0, 3),
                    x, chartY + 69, Theme.MUTED);
        }
        return chartY + chartH;
    }

    private int configs(DrawContext ctx, int top) {
        button(ctx, 16, top, 120, "Save as new config", () -> {
            List<String> names = Config.presets();
            int n = 1;
            while (names.contains("config-" + n)) n++;
            Config.savePreset("config-" + n);
        });
        int y = top + 24;
        for (String name : Config.presets()) {
            Theme.card(ctx, 16, y, width - 32, 24, false, false);
            ctx.drawTextWithShadow(textRenderer, name, 26, y + 8, Theme.TEXT);
            button(ctx, width - 116, y + 4, 40, "Load", () -> Config.loadPreset(name));
            button(ctx, width - 72, y + 4, 48, "Update", () -> Config.savePreset(name));
            y += 28;
        }
        return y;
    }

    private void button(DrawContext ctx, int x, int y, int w, String label, Runnable action) {
        Theme.rounded(ctx, x, y, w, 16, Theme.accent());
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 4, Theme.TEXT);
        hits.add(new Hit(x, y, w, 16, action, null));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        // Last drawn wins, so small buttons beat the card under them.
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!h.contains(click.x(), click.y())) continue;
            Runnable action = click.button() == 1 ? h.right : h.left;
            if (action != null) {
                action.run();
                if (Modules.on("sounds")) {
                    client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1f));
                }
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (vertical * 22)));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        int c = input.codepoint();
        if (search.length() < 20 && (Character.isLetterOrDigit(c) || c == ' ')) {
            search += new String(Character.toChars(c));
            editing = null;
            scroll = 0;
            if (tab == Module.Tab.PROFILE || tab == Module.Tab.CONFIGS) tab = Module.Tab.RENDER;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
