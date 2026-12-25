package dev.kyotoao;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.TreeMap;

/** Profile numbers, kept only on this computer. */
public class Stats {
    public long playTicks, blocks, jumps;
    public double distance;
    public TreeMap<String, Long> daily = new TreeMap<>();

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kyotoao").resolve("stats.json");
    public static Stats now = new Stats();

    public void tick() {
        playTicks++;
        daily.merge(LocalDate.now().toString(), 1L, Long::sum);
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Stats read = new Gson().fromJson(Files.readString(FILE), Stats.class);
                if (read != null) now = read;
            }
        } catch (Exception e) {
            KyotoAO.LOG.warn("Could not read stats", e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, new Gson().toJson(now));
        } catch (Exception e) {
            KyotoAO.LOG.warn("Could not save stats", e);
        }
    }
}
