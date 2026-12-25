package com.errenx.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Feature menu: category tabs on top, a scrolling grid of glowing cards below. */
public class ErrenxScreen extends Screen {
    private static final int CARD_W = 104, CARD_H = 70, GAP = 6, HEADER = 50, FOOTER = 30;
    private static final String[] TABS = {"Cosmetics", "Visuals", "Effects", "PvP", "Colors"};
    private static int tab; // remembered between openings

    private record Option(String name, String info, Item icon, BooleanSupplier get, Runnable flip) {}

    private final KeyBinding openKey;
    private int scroll;

    public ErrenxScreen(KeyBinding openKey) {
        super(Text.literal("Errenx Client"));
        this.openKey = openKey;
    }

    private List<Option> options() {
        Config c = ErrenxClient.config;
        List<Option> list = new ArrayList<>();
        if (tab == 0) {
            add(list, "Cape", "Waving cape with the E emblem", Items.PURPLE_BANNER, () -> c.cape, () -> c.cape = !c.cape);
            add(list, "Wings", "Feathered wings on your back", Items.ELYTRA, () -> c.wings, () -> c.wings = !c.wings);
            add(list, "Wing Style", Config.WING_STYLES[Math.floorMod(c.wingStyle, Config.WING_STYLES.length)] + " (click)",
                    Items.FEATHER, () -> c.wings,
                    () -> c.wingStyle = Math.floorMod(c.wingStyle + 1, Config.WING_STYLES.length));
            add(list, "Dark Angel", "Little angel on your shoulder", Items.WITHER_SKELETON_SKULL, () -> c.darkAngel, () -> c.darkAngel = !c.darkAngel);
            add(list, "Halo", "Ring above your head", Items.GLOWSTONE_DUST, () -> c.halo, () -> c.halo = !c.halo);
            add(list, "Horns", "Small devil horns", Items.GOAT_HORN, () -> c.horns, () -> c.horns = !c.horns);
            add(list, "Cone Hat", "Flat pointed hat", Items.LEATHER_HELMET, () -> c.hat, () -> c.hat = !c.hat);
            add(list, "Gold Hat", "Shiny golden hat", Items.GOLDEN_HELMET, () -> c.goldHat, () -> c.goldHat = !c.goldHat);
            add(list, "Orbs", "Lights circling you", Items.ENDER_PEARL, () -> c.orbs, () -> c.orbs = !c.orbs);
            add(list, "Trail", "Sparks behind you as you move", Items.FIREWORK_ROCKET, () -> c.trail, () -> c.trail = !c.trail);
        } else if (tab == 1) {
            add(list, "Fullbright", "See clearly in the dark", Items.GLOWSTONE, () -> c.fullbright, () -> c.fullbright = !c.fullbright);
            add(list, "Crosshair", "Custom crosshair", Items.TARGET, () -> c.crosshair, () -> c.crosshair = !c.crosshair);
            add(list, "Hit Particles", "Sparks when you hit", Items.NETHER_STAR, () -> c.hitParticles, () -> c.hitParticles = !c.hitParticles);
            add(list, "Block Outline", "Colored block selection", Items.GLASS, () -> c.blockOutline, () -> c.blockOutline = !c.blockOutline);
            add(list, "No Hurt Shake", "Camera stays still on damage", Items.SHIELD, () -> c.noHurtCam, () -> c.noHurtCam = !c.noHurtCam);
            add(list, "Low Fire", "Fire covers less screen", Items.BLAZE_POWDER, () -> c.lowFire, () -> c.lowFire = !c.lowFire);
            add(list, "Watermark", "Client name on screen", Items.NAME_TAG, () -> c.watermark, () -> c.watermark = !c.watermark);
            add(list, "Low Hands", "Items held lower", Items.DIAMOND_SWORD, () -> c.lowHands, () -> c.lowHands = !c.lowHands);
            add(list, "Less Explosions", "Fewer explosion particles", Items.TNT, () -> c.lessExplosions, () -> c.lessExplosions = !c.lessExplosions);
        } else if (tab == 2) {
            screen(list, 1, "Color split look", Items.PRISMARINE_SHARD);
            screen(list, 2, "Soft glowing blur", Items.GLOW_INK_SAC);
            screen(list, 3, "Neon cyber look", Items.REDSTONE);
            screen(list, 4, "Dreamy soft colors", Items.PINK_PETALS);
            add(list, "Glass", "See-through body (yours, press F5)", Items.GLASS_PANE, () -> c.glass, () -> c.glass = !c.glass);
            add(list, "Cloud Sky", "Rainbow clouds", Items.PHANTOM_MEMBRANE, () -> c.cloudSky, () -> c.cloudSky = !c.cloudSky);
            add(list, "Name Tags", "Theme marks on player names", Items.OAK_SIGN, () -> c.nameTags, () -> c.nameTags = !c.nameTags);
            add(list, "Place Animation", "Growing box on placed blocks", Items.OBSIDIAN, () -> c.placeAnimation, () -> c.placeAnimation = !c.placeAnimation);
            add(list, "Mist", "Low fog puffs around you", Items.WHITE_WOOL, () -> c.mist, () -> c.mist = !c.mist);
            add(list, "Knife Animation", "Spin, flip and sway your knife", Items.IRON_SWORD, () -> c.knifeAnimation, () -> c.knifeAnimation = !c.knifeAnimation);
            add(list, "Sword Slash", "Colored arc on swings", Items.NETHERITE_SWORD, () -> c.swordSlash, () -> c.swordSlash = !c.swordSlash);
            add(list, "Ambience", "Glowing motes in the air", Items.END_ROD, () -> c.ambience, () -> c.ambience = !c.ambience);
            add(list, "Afterglow", "Light burst on defeats", Items.TOTEM_OF_UNDYING, () -> c.afterglow, () -> c.afterglow = !c.afterglow);
            add(list, "Hit Splash", "Color splash on hits", Items.MAGMA_CREAM, () -> c.hitSplash, () -> c.hitSplash = !c.hitSplash);
            add(list, "Haze", "Tinted screen edges", Items.PURPLE_DYE, () -> c.haze, () -> c.haze = !c.haze);
            add(list, "Rainbow", "Cycle the theme color", Items.PRISMARINE_CRYSTALS, () -> c.rainbow, () -> c.rainbow = !c.rainbow);
            add(list, "Sunset Sky", "Evening sky for you only", Items.CLOCK, () -> c.sunsetSky, () -> c.sunsetSky = !c.sunsetSky);
            add(list, "Place Sparkle", "Sparks on placed blocks", Items.AMETHYST_SHARD, () -> c.placeEffect, () -> c.placeEffect = !c.placeEffect);
            add(list, "Freelook", "Hold Alt to look around", Items.SPYGLASS, () -> c.freelook, () -> c.freelook = !c.freelook);
        } else if (tab == 3) {
            add(list, "CPvP Counter", "Crystals, obsidian, totems", Items.END_CRYSTAL, () -> c.itemCounter, () -> c.itemCounter = !c.itemCounter);
            add(list, "Keystrokes", "Shows WASD and mouse", Items.OAK_BUTTON, () -> c.keystrokes, () -> c.keystrokes = !c.keystrokes);
            add(list, "CPS", "Clicks per second", Items.LEVER, () -> c.cps, () -> c.cps = !c.cps);
            add(list, "FPS", "Frames per second", Items.ITEM_FRAME, () -> c.fps, () -> c.fps = !c.fps);
            add(list, "Ping", "Server delay", Items.COMPASS, () -> c.ping, () -> c.ping = !c.ping);
            add(list, "Armor HUD", "Armor durability", Items.DIAMOND_CHESTPLATE, () -> c.armor, () -> c.armor = !c.armor);
            add(list, "Potion Timers", "Time left on effects", Items.POTION, () -> c.potions, () -> c.potions = !c.potions);
            add(list, "Coordinates", "Your position", Items.MAP, () -> c.coords, () -> c.coords = !c.coords);
            add(list, "Combo", "Hit streak counter", Items.IRON_SWORD, () -> c.combo, () -> c.combo = !c.combo);
            add(list, "Reach Info", "Distance of your last hit", Items.STICK, () -> c.reach, () -> c.reach = !c.reach);
            add(list, "Toggle Sprint", "Stay sprinting", Items.LEATHER_BOOTS, () -> c.toggleSprint, () -> c.toggleSprint = !c.toggleSprint);
            add(list, "Speed", "Blocks per second", Items.SUGAR, () -> c.speed, () -> c.speed = !c.speed);
            add(list, "Clock", "Real time of day", Items.CLOCK, () -> c.clock, () -> c.clock = !c.clock);
        } else {
            Item[] dyes = {Items.PURPLE_DYE, Items.RED_DYE, Items.LIGHT_BLUE_DYE, Items.LIME_DYE, Items.YELLOW_DYE};
            for (int i = 0; i < Config.THEME_NAMES.length; i++) {
                int theme = i;
                add(list, Config.THEME_NAMES[i], "Theme color", dyes[i],
                        () -> Math.floorMod(c.theme, Config.THEME_NAMES.length) == theme, () -> c.theme = theme);
            }
        }
        return list;
    }

    private static void add(List<Option> list, String name, String info, Item icon, BooleanSupplier get, Runnable flip) {
        list.add(new Option(name, info, icon, get, flip));
    }

    /** One card per screen effect; only one can be on at a time. */
    private static void screen(List<Option> list, int index, String info, Item icon) {
        Config c = ErrenxClient.config;
        add(list, Config.SCREEN_EFFECTS[index], info, icon, () -> c.screenEffect == index,
                () -> c.screenEffect = c.screenEffect == index ? 0 : index);
    }

    private int columns() { return Math.max(2, Math.min(4, (width - 32) / (CARD_W + GAP))); }
    private int panelW() { return columns() * (CARD_W + GAP) + GAP; }
    private int panelH() { return Math.min(height - 16, 320); }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int gridTop() { return top() + HEADER; }
    private int gridBottom() { return top() + panelH() - FOOTER; }
    private int cardX(int i) { return left() + GAP + (i % columns()) * (CARD_W + GAP); }
    private int cardY(int i) { return gridTop() + 2 + (i / columns()) * (CARD_H + GAP) - scroll; }
    private int tabW() { return (panelW() - GAP * 2) / TABS.length; }

    private int maxScroll() {
        int rows = (options().size() + columns() - 1) / columns();
        return Math.max(0, rows * (CARD_H + GAP) - (gridBottom() - gridTop()));
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** A few see-through layers around a box, so it looks lit. */
    private static void glow(DrawContext context, int x, int y, int w, int h, int rgb) {
        for (int i = 1; i <= 3; i++) {
            context.drawStrokedRectangle(x - i, y - i, w + i * 2, h + i * 2, (0x50 / i) << 24 | rgb);
        }
    }

    private void centered(DrawContext context, String text, int x, int y, int color) {
        context.drawCenteredTextWithShadow(textRenderer, text, x, y, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta); // blurred game behind
        Config c = ErrenxClient.config;
        int rgb = c.light();
        int accent = 0xFF000000 | rgb;
        int x = left(), y = top(), w = panelW(), h = panelH();
        scroll = Math.min(scroll, maxScroll());

        glow(context, x, y, w, h, rgb);
        context.fill(x, y, x + w, y + h, 0xE80C0C12);
        context.fillGradient(x, y, x + w, y + HEADER - 4, 0x60000000 | c.dark(), 0);
        centered(context, "E R R E N X", x + w / 2, y + 9, accent);

        for (int i = 0; i < TABS.length; i++) {
            int tx = x + GAP + i * tabW(), ty = y + 24;
            boolean hover = inside(mouseX, mouseY, tx, ty, tabW(), 18);
            context.fill(tx + 1, ty, tx + tabW() - 1, ty + 18, i == tab ? 0x50000000 | rgb : hover ? 0x30FFFFFF : 0x18FFFFFF);
            if (i == tab) context.fill(tx + 1, ty + 16, tx + tabW() - 1, ty + 18, accent);
            centered(context, TABS[i], tx + tabW() / 2, ty + 5, i == tab ? 0xFFFFFFFF : 0xFFA0A0AE);
        }

        context.enableScissor(x, gridTop(), x + w, gridBottom());
        List<Option> options = options();
        for (int i = 0; i < options.size(); i++) {
            Option o = options.get(i);
            int cx = cardX(i), cy = cardY(i);
            boolean on = o.get().getAsBoolean();
            boolean hover = inside(mouseX, mouseY, cx, cy, CARD_W, CARD_H)
                    && mouseY >= gridTop() && mouseY < gridBottom();
            if (on) glow(context, cx, cy, CARD_W, CARD_H, rgb);
            context.fill(cx, cy, cx + CARD_W, cy + CARD_H, hover ? 0xFF24242F : 0xFF15151D);
            if (on) {
                context.fillGradient(cx, cy, cx + CARD_W, cy + CARD_H, 0, 0x48000000 | rgb);
                context.drawStrokedRectangle(cx, cy, CARD_W, CARD_H, accent);
            }
            context.drawItem(o.icon().getDefaultStack(), cx + 6, cy + 6);

            // glowing switch in the top right corner
            int sx = cx + CARD_W - 26, sy = cy + 8;
            if (on) glow(context, sx, sy, 20, 10, rgb);
            context.fill(sx, sy, sx + 20, sy + 10, on ? accent : 0xFF3A3A45);
            int knob = on ? sx + 11 : sx + 1;
            context.fill(knob, sy + 1, knob + 8, sy + 9, on ? 0xFFFFFFFF : 0xFF8A8A99);

            context.drawTextWithShadow(textRenderer, o.name(), cx + 6, cy + 27, on ? 0xFFFFFFFF : 0xFFB0B0BC);
            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(o.info()), CARD_W - 12);
            for (int line = 0; line < Math.min(3, lines.size()); line++) {
                context.drawTextWithShadow(textRenderer, lines.get(line), cx + 6, cy + 39 + line * 10, 0xFF77778A);
            }
        }
        context.disableScissor();

        if (maxScroll() > 0) {
            int track = gridBottom() - gridTop();
            int bar = Math.max(16, track * track / (track + maxScroll()));
            int by = gridTop() + (track - bar) * scroll / maxScroll();
            context.fill(x + w - 3, by, x + w - 1, by + bar, accent);
        }

        int bx = x + w / 2 - 45, by = y + h - 23;
        boolean editHover = inside(mouseX, mouseY, bx, by, 90, 18);
        context.fill(bx, by, bx + 90, by + 18, editHover ? accent : 0xFF282836);
        centered(context, "Edit HUD", x + w / 2, by + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click event, boolean doubled) {
        if (event.button() != 0) return super.mouseClicked(event, doubled);
        double mouseX = event.x(), mouseY = event.y();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mouseX, mouseY, left() + GAP + i * tabW(), top() + 24, tabW(), 18)) {
                tab = i;
                scroll = 0;
                return click();
            }
        }
        if (inside(mouseX, mouseY, left() + panelW() / 2 - 45, top() + panelH() - 23, 90, 18)) {
            click();
            client.setScreen(new HudEditorScreen());
            return true;
        }
        if (mouseY >= gridTop() && mouseY < gridBottom()) {
            List<Option> options = options();
            for (int i = 0; i < options.size(); i++) {
                if (inside(mouseX, mouseY, cardX(i), cardY(i), CARD_W, CARD_H)) {
                    options.get(i).flip().run();
                    return click();
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (vertical * 24)));
        return true;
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
