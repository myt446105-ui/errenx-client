package com.errenx.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Custom-drawn menu: tabs on the left, switch cards on the right. */
public class ErrenxScreen extends Screen {
    private static final int W = 340, H = 222, SIDE = 90, CARD_W = 115, CARD_H = 23;
    private static final String[] TABS = {"Cosmetics", "Visuals", "Effects", "PvP", "Colors"};
    private static int tab; // remembered between openings

    private record Option(String name, BooleanSupplier get, Runnable flip) {}

    private final KeyBinding openKey;

    public ErrenxScreen(KeyBinding openKey) {
        super(Text.literal("Errenx Client"));
        this.openKey = openKey;
    }

    private List<Option> options() {
        Config c = ErrenxClient.config;
        List<Option> list = new ArrayList<>();
        if (tab == 0) {
            list.add(new Option("Cape", () -> c.cape, () -> c.cape = !c.cape));
            list.add(new Option("Wings", () -> c.wings, () -> c.wings = !c.wings));
            list.add(new Option(Config.WING_STYLES[Math.floorMod(c.wingStyle, Config.WING_STYLES.length)],
                    () -> c.wings, () -> c.wingStyle = Math.floorMod(c.wingStyle + 1, Config.WING_STYLES.length)));
            list.add(new Option("Dark Angel", () -> c.darkAngel, () -> c.darkAngel = !c.darkAngel));
            list.add(new Option("Halo", () -> c.halo, () -> c.halo = !c.halo));
            list.add(new Option("Horns", () -> c.horns, () -> c.horns = !c.horns));
            list.add(new Option("Cone Hat", () -> c.hat, () -> c.hat = !c.hat));
            list.add(new Option("Gold Hat", () -> c.goldHat, () -> c.goldHat = !c.goldHat));
            list.add(new Option("Orbs", () -> c.orbs, () -> c.orbs = !c.orbs));
            list.add(new Option("Trail", () -> c.trail, () -> c.trail = !c.trail));
        } else if (tab == 1) {
            list.add(new Option("Fullbright", () -> c.fullbright, () -> c.fullbright = !c.fullbright));
            list.add(new Option("Crosshair", () -> c.crosshair, () -> c.crosshair = !c.crosshair));
            list.add(new Option("Hit Particles", () -> c.hitParticles, () -> c.hitParticles = !c.hitParticles));
            list.add(new Option("Block Outline", () -> c.blockOutline, () -> c.blockOutline = !c.blockOutline));
            list.add(new Option("No Hurt Shake", () -> c.noHurtCam, () -> c.noHurtCam = !c.noHurtCam));
            list.add(new Option("Low Fire", () -> c.lowFire, () -> c.lowFire = !c.lowFire));
            list.add(new Option("Watermark", () -> c.watermark, () -> c.watermark = !c.watermark));
            list.add(new Option("Low Hands", () -> c.lowHands, () -> c.lowHands = !c.lowHands));
            list.add(new Option("Less Explosions", () -> c.lessExplosions, () -> c.lessExplosions = !c.lessExplosions));
        } else if (tab == 2) {
            list.add(new Option("Screen: " + Config.SCREEN_EFFECTS[Math.floorMod(c.screenEffect, Config.SCREEN_EFFECTS.length)],
                    () -> c.screenEffect != 0,
                    () -> c.screenEffect = Math.floorMod(c.screenEffect + 1, Config.SCREEN_EFFECTS.length)));
            list.add(new Option("Sword Slash", () -> c.swordSlash, () -> c.swordSlash = !c.swordSlash));
            list.add(new Option("Ambience", () -> c.ambience, () -> c.ambience = !c.ambience));
            list.add(new Option("Afterglow", () -> c.afterglow, () -> c.afterglow = !c.afterglow));
            list.add(new Option("Hit Splash", () -> c.hitSplash, () -> c.hitSplash = !c.hitSplash));
            list.add(new Option("Haze", () -> c.haze, () -> c.haze = !c.haze));
            list.add(new Option("Rainbow", () -> c.rainbow, () -> c.rainbow = !c.rainbow));
            list.add(new Option("Sunset Sky", () -> c.sunsetSky, () -> c.sunsetSky = !c.sunsetSky));
            list.add(new Option("Place Sparkle", () -> c.placeEffect, () -> c.placeEffect = !c.placeEffect));
            list.add(new Option("Freelook (Alt)", () -> c.freelook, () -> c.freelook = !c.freelook));
        } else if (tab == 3) {
            list.add(new Option("CPvP Counter", () -> c.itemCounter, () -> c.itemCounter = !c.itemCounter));
            list.add(new Option("Keystrokes", () -> c.keystrokes, () -> c.keystrokes = !c.keystrokes));
            list.add(new Option("CPS", () -> c.cps, () -> c.cps = !c.cps));
            list.add(new Option("FPS", () -> c.fps, () -> c.fps = !c.fps));
            list.add(new Option("Ping", () -> c.ping, () -> c.ping = !c.ping));
            list.add(new Option("Armor HUD", () -> c.armor, () -> c.armor = !c.armor));
            list.add(new Option("Potion Timers", () -> c.potions, () -> c.potions = !c.potions));
            list.add(new Option("Coordinates", () -> c.coords, () -> c.coords = !c.coords));
            list.add(new Option("Combo", () -> c.combo, () -> c.combo = !c.combo));
            list.add(new Option("Reach Info", () -> c.reach, () -> c.reach = !c.reach));
            list.add(new Option("Toggle Sprint", () -> c.toggleSprint, () -> c.toggleSprint = !c.toggleSprint));
            list.add(new Option("Speed", () -> c.speed, () -> c.speed = !c.speed));
            list.add(new Option("Clock", () -> c.clock, () -> c.clock = !c.clock));
        }
        return list;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int cardX(int i) { return left() + SIDE + 8 + (i % 2) * (CARD_W + 6); }
    private int cardY(int i) { return top() + 34 + (i / 2) * (CARD_H + 4); }
    private int swatchY(int i) { return top() + 34 + i * 31; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta); // blurred game behind
        Config c = ErrenxClient.config;
        int accent = 0xFF000000 | c.light();
        int x = left(), y = top();

        context.fill(x, y, x + W, y + H, 0xF0121218);
        context.fill(x, y, x + SIDE, y + H, 0xFF0B0B10);
        context.fillGradient(x, y, x + W, y + 3, accent, 0xFF000000 | c.dark());
        context.drawTextWithShadow(textRenderer, "ERRENX", x + 12, y + 14, accent);
        context.drawTextWithShadow(textRenderer, "CLIENT", x + 12, y + 25, 0xFF8A8A99);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 48 + i * 24;
            boolean hover = inside(mouseX, mouseY, x, ty, SIDE, 20);
            if (i == tab || hover) context.fill(x, ty, x + SIDE, ty + 20, i == tab ? 0xFF1E1E2A : 0xFF16161F);
            if (i == tab) context.fill(x, ty, x + 3, ty + 20, accent);
            context.drawTextWithShadow(textRenderer, TABS[i], x + 12, ty + 6, i == tab ? 0xFFFFFFFF : 0xFFA0A0AE);
        }

        boolean editHover = inside(mouseX, mouseY, x + 8, y + H - 28, SIDE - 16, 20);
        context.fill(x + 8, y + H - 28, x + SIDE - 8, y + H - 8, editHover ? accent : 0xFF282836);
        context.drawCenteredTextWithShadow(textRenderer, "Edit HUD", x + SIDE / 2, y + H - 22, 0xFFFFFFFF);

        context.drawTextWithShadow(textRenderer, TABS[tab], x + SIDE + 8, y + 16, 0xFFFFFFFF);

        List<Option> options = options();
        for (int i = 0; i < options.size(); i++) {
            Option o = options.get(i);
            int cx = cardX(i), cy = cardY(i);
            boolean on = o.get().getAsBoolean();
            boolean hover = inside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
            context.fill(cx, cy, cx + CARD_W, cy + CARD_H, hover ? 0xFF282836 : 0xFF1C1C27);
            if (on) context.drawStrokedRectangle(cx, cy, CARD_W, CARD_H, accent);
            context.drawTextWithShadow(textRenderer, o.name(), cx + 7, cy + 8, on ? 0xFFFFFFFF : 0xFF9A9AA8);
            int sx = cx + CARD_W - 27, sy = cy + 7;
            context.fill(sx, sy, sx + 20, sy + 10, on ? accent : 0xFF45454F);
            int knob = on ? sx + 11 : sx + 1;
            context.fill(knob, sy + 1, knob + 8, sy + 9, 0xFFFFFFFF);
        }

        if (tab == 4) {
            for (int i = 0; i < Config.THEME_NAMES.length; i++) {
                int cx = cardX(0), cy = swatchY(i);
                boolean selected = Math.floorMod(c.theme, Config.THEME_NAMES.length) == i;
                boolean hover = inside(mouseX, mouseY, cx, cy, 236, 26);
                context.fill(cx, cy, cx + 236, cy + 26, hover ? 0xFF282836 : 0xFF1C1C27);
                context.fillGradient(cx + 5, cy + 5, cx + 45, cy + 21,
                        0xFF000000 | Config.lightOf(i), 0xFF000000 | Config.darkOf(i));
                context.drawTextWithShadow(textRenderer, Config.THEME_NAMES[i], cx + 54, cy + 9, 0xFFFFFFFF);
                if (selected) context.drawStrokedRectangle(cx, cy, 236, 26, accent);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click event, boolean doubled) {
        if (event.button() != 0) return super.mouseClicked(event, doubled);
        double mouseX = event.x(), mouseY = event.y();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mouseX, mouseY, left(), top() + 48 + i * 24, SIDE, 20)) {
                tab = i;
                return click();
            }
        }
        if (inside(mouseX, mouseY, left() + 8, top() + H - 28, SIDE - 16, 20)) {
            click();
            client.setScreen(new HudEditorScreen());
            return true;
        }
        List<Option> options = options();
        for (int i = 0; i < options.size(); i++) {
            if (inside(mouseX, mouseY, cardX(i), cardY(i), CARD_W, CARD_H)) {
                options.get(i).flip().run();
                return click();
            }
        }
        if (tab == 4) {
            for (int i = 0; i < Config.THEME_NAMES.length; i++) {
                if (inside(mouseX, mouseY, cardX(0), swatchY(i), 236, 26)) {
                    ErrenxClient.config.theme = i;
                    return click();
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    private boolean click() {
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (openKey.matchesKey(input)) { // press the menu key again to close
            close();
            return true;
        }
        return super.keyPressed(input);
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
