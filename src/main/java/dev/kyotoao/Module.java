package dev.kyotoao;

import net.minecraft.item.Item;
import java.util.ArrayList;
import java.util.List;

public class Module {
    public enum Tab { PROFILE, RENDER, HUD, COSMETICS, CLIENT, CONFIGS }

    public static class Setting {
        public final String name;
        public final double min, max, step;
        public double value;

        Setting(String name, double value, double min, double max, double step) {
            this.name = name; this.value = value; this.min = min; this.max = max; this.step = step;
        }

        public void nudge(int dir) { value = Math.max(min, Math.min(max, value + dir * step)); }
    }

    public final String id, name, description;
    public final Tab tab;
    public final Item icon;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    /** HUD position and last drawn size. */
    public int x, y, width, height;

    Module(String id, String name, String description, Tab tab, Item icon) {
        this.id = id; this.name = name; this.description = description; this.tab = tab; this.icon = icon;
    }

    Module setting(String name, double value, double min, double max, double step) {
        settings.add(new Setting(name, value, min, max, step));
        return this;
    }

    public double get(String settingName) {
        for (Setting s : settings) if (s.name.equals(settingName)) return s.value;
        return 0;
    }
}
