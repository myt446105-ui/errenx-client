package com.errenx.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean cape = true;
    public boolean wings = true;
    public boolean halo = true;
    public boolean hat = false;
    public boolean trail = false;
    public boolean fullbright = false;
    public boolean crosshair = true;
    public boolean hitParticles = true;
    public boolean blockOutline = true;
    public boolean noHurtCam = false;
    public boolean lowFire = true;
    public boolean watermark = true;
    public boolean darkAngel = true;
    public boolean horns = false;
    public boolean orbs = false;
    public int wingStyle = 0;
    public boolean keystrokes = true;
    public boolean cps = true;
    public boolean fps = true;
    public boolean ping = true;
    public boolean armor = true;
    public boolean potions = true;
    public boolean coords = false;
    public boolean combo = true;
    public boolean reach = false;
    public boolean toggleSprint = false;
    public boolean lowHands = true;
    public boolean lessExplosions = true;
    public boolean itemCounter = true;
    public boolean speed = false;
    public boolean clock = false;
    /** Saved HUD module offsets, by module name. */
    public java.util.Map<String, int[]> hud = new java.util.HashMap<>();
    public boolean ambience = true;
    public boolean afterglow = true;
    public boolean hitSplash = true;
    public boolean haze = false;
    public boolean rainbow = false;
    public boolean goldHat = false;
    public boolean freelook = false;
    public boolean sunsetSky = false;
    public boolean placeEffect = true;
    public boolean placeAnimation = true;
    public boolean mist = false;
    public boolean glass = false;
    public boolean cloudSky = false;
    public boolean nameTags = true;
    public boolean knifeAnimation = true;
    public int screenEffect = 0;
    public boolean swordSlash = true;
    public int theme = 0;

    public static final String[] SCREEN_EFFECTS = {"Off", "Chroma", "Bokeh", "Cyber", "Dream"};

    public static final String[] WING_STYLES = {"Black+White", "White", "Black", "Theme", "Void"};

    public static final String[] THEME_NAMES = {"Purple", "Crimson", "Ice", "Emerald", "Gold"};
    private static final int[][] THEMES = {
        {0x9B4DFF, 0x3A0CA3}, {0xFF2E4C, 0x5C0011}, {0x7DF9FF, 0x1565C0},
        {0x3CFF9B, 0x00593A}, {0xFFD54A, 0x9A5B00}
    };

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("errenx.json");

    public static int lightOf(int i) { return THEMES[i][0]; }
    public static int darkOf(int i) { return THEMES[i][1]; }
    public int light() { return rainbow ? net.minecraft.util.math.MathHelper.hsvToRgb(
            (System.currentTimeMillis() % 6000L) / 6000f, 0.7f, 1f) & 0xFFFFFF : THEMES[Math.floorMod(theme, THEMES.length)][0]; }
    public int dark() { return THEMES[Math.floorMod(theme, THEMES.length)][1]; }

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            ErrenxClient.LOGGER.warn("Could not read config, using defaults", e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            ErrenxClient.LOGGER.warn("Could not save config", e);
        }
    }
}
