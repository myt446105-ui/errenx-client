package dev.kyotoao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("kyotoao");
    private static final Path CURRENT = DIR.resolve("current.json");
    private static final Path PRESETS = DIR.resolve("presets");

    public static void load() { read(CURRENT); }
    public static void save() { write(CURRENT); }
    public static void savePreset(String name) { write(PRESETS.resolve(name + ".json")); }
    public static void loadPreset(String name) { read(PRESETS.resolve(name + ".json")); save(); }

    public static List<String> presets() {
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(PRESETS)) return names;
        try (Stream<Path> files = Files.list(PRESETS)) {
            files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json")).sorted()
                    .forEach(n -> names.add(n.substring(0, n.length() - 5)));
        } catch (IOException e) {
            KyotoAO.LOG.warn("Could not list configs", e);
        }
        return names;
    }

    private static void write(Path path) {
        JsonObject root = new JsonObject();
        for (Module m : Modules.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("x", m.x);
            o.addProperty("y", m.y);
            for (Module.Setting s : m.settings) o.addProperty("s:" + s.name, s.value);
            root.add(m.id, o);
        }
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
        } catch (IOException e) {
            KyotoAO.LOG.warn("Could not save {}", path, e);
        }
    }

    private static void read(Path path) {
        if (!Files.exists(path)) return;
        try {
            JsonObject root = GSON.fromJson(Files.readString(path), JsonObject.class);
            for (Module m : Modules.all()) {
                if (!root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                if (o.has("x")) m.x = o.get("x").getAsInt();
                if (o.has("y")) m.y = o.get("y").getAsInt();
                for (Module.Setting s : m.settings) {
                    if (o.has("s:" + s.name)) s.value = o.get("s:" + s.name).getAsDouble();
                }
            }
        } catch (Exception e) {
            KyotoAO.LOG.warn("Could not read {}", path, e);
        }
    }
}
