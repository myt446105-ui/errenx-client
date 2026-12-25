package dev.kyotoao;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import dev.kyotoao.Module.Tab;

public final class Modules {
    private static final Map<String, Module> ALL = new LinkedHashMap<>();
    private static int hudSlot = 0;

    static {
        render("zoom", "Zoom", "Smooth zoom while you hold C", Items.SPYGLASS).setting("Power", 4, 2, 10, 1);
        render("crosshair", "Custom Crosshair", "Your own crosshair shape and size", Items.TARGET)
                .setting("Size", 4, 1, 12, 1).setting("Gap", 2, 0, 8, 1);
        render("hitripple", "Hit Ripple", "A ring of light where your hits land", Items.HEART_OF_THE_SEA);
        render("norain", "Clear Skies", "Hides rain, only on your screen", Items.SUNFLOWER);

        hud("modules", "Active Modules", "List of everything switched on", Items.BOOK);
        hud("armor", "Armor Status", "Durability of what you wear", Items.IRON_CHESTPLATE);
        hud("clock", "Clock", "Real-world time", Items.CLOCK);
        hud("coords", "Coordinates", "Where you are", Items.MAP);
        hud("cps", "CPS", "Clicks per second", Items.STONE_BUTTON);
        hud("direction", "Direction", "Which way you face", Items.COMPASS);
        hud("fps", "FPS", "Frames per second with a graph", Items.REDSTONE);
        hud("keys", "Keystrokes", "Movement keys and clicks", Items.OAK_BUTTON);
        hud("memory", "Memory", "Memory the game is using", Items.CHEST);
        hud("ping", "Ping", "Your connection to the server", Items.ENDER_PEARL);
        hud("potions", "Potion Effects", "Active effects and timers", Items.POTION);
        hud("server", "Server", "Address of your server", Items.BEACON);
        hud("session", "Session Time", "How long you have played", Items.REPEATER);
        hud("speed", "Speed", "How fast you move", Items.FEATHER);
        hud("target", "Target HUD", "Health of whoever you aim at", Items.BOW);
        hud("watermark", "Watermark", "The KyotoAO mark", Items.CHERRY_SAPLING);

        cosmetic("aura", "Aura", "Soft light around you", Items.GLOWSTONE_DUST);
        cosmetic("halo", "Halo", "A glowing ring over your head", Items.GOLD_INGOT);
        cosmetic("jump", "Jump Circles", "A ring of light where you jump", Items.SLIME_BALL);
        cosmetic("trail", "Trail", "A trail of light behind you", Items.BLAZE_POWDER);

        add(new Module("sounds", "Menu Sounds", "Click sounds in the menu", Tab.CLIENT, Items.NOTE_BLOCK)).enabled = true;
        add(new Module("theme", "Interface", "Accent colour and HUD background", Tab.CLIENT, Items.PAINTING))
                .setting("Colour", 0, 0, 5, 1).setting("HUD opacity", 6, 0, 10, 1).enabled = true;
    }

    private static Module add(Module m) { ALL.put(m.id, m); return m; }
    private static Module render(String id, String n, String d, Item i) { return add(new Module(id, n, d, Tab.RENDER, i)); }
    private static Module cosmetic(String id, String n, String d, Item i) { return add(new Module(id, n, d, Tab.COSMETICS, i)); }

    private static Module hud(String id, String n, String d, Item i) {
        Module m = add(new Module(id, n, d, Tab.HUD, i));
        m.x = 4 + (hudSlot / 9) * 120;
        m.y = 4 + (hudSlot % 9) * 24;
        hudSlot++;
        return m;
    }

    public static Module get(String id) { return ALL.get(id); }
    public static boolean on(String id) { return ALL.get(id).enabled; }
    public static List<Module> all() { return new ArrayList<>(ALL.values()); }
}
