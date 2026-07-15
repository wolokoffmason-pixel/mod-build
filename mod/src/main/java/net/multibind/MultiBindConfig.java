package net.multibind;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON-backed config.
 *
 * File layout ({@code config/multibind.json}):
 *
 * <pre>{@code
 * {
 *   "extras": {
 *     "key.attack":     ["key.keyboard.f", "key.mouse.button.4"],
 *     "key.jump":       ["key.keyboard.space"],
 *     "key.inventory":  []
 *   }
 * }
 * }</pre>
 *
 * Keys are the vanilla {@code translationKey} of each {@code KeyBinding}
 * (e.g. {@code "key.attack"}). Values are the InputUtil.Key translation keys
 * (e.g. {@code "key.keyboard.f"}, {@code "key.mouse.left"}).
 */
public final class MultiBindConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path filePath() {
        return FabricLoader.getInstance().getConfigDir().resolve("multibind.json");
    }

    public Map<String, List<String>> extras = new HashMap<>();

    public static MultiBindConfig load() {
        Path path = filePath();
        try {
            if (Files.exists(path)) {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                MultiBindConfig c = GSON.fromJson(json, MultiBindConfig.class);
                if (c == null) c = new MultiBindConfig();
                if (c.extras == null) c.extras = new HashMap<>();
                return c;
            }
        } catch (Exception e) {
            MultiBindMod.LOGGER.warn("[MultiBind] Failed to load config, using defaults", e);
        }
        return new MultiBindConfig();
    }

    public void save() {
        Path path = filePath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            MultiBindMod.LOGGER.error("[MultiBind] Failed to save config", e);
        }
    }

    /** Read-only view of the extras list for a given keybind translation key. */
    public List<String> getExtras(String translationKey) {
        List<String> list = extras.get(translationKey);
        return list == null ? Collections.emptyList() : Collections.unmodifiableList(list);
    }

    /**
     * Store the raw list for a keybind. Nulls / blanks / duplicates are stripped and
     * the list is trimmed to {@link MultiBindMod#EXTRAS_PER_ACTION}.
     */
    public void setExtras(String translationKey, List<String> keys) {
        List<String> clean = new ArrayList<>();
        if (keys != null) {
            for (String k : keys) {
                if (k == null || k.isBlank() || k.equals("key.keyboard.unknown")) continue;
                if (!clean.contains(k)) clean.add(k);
                if (clean.size() >= MultiBindMod.EXTRAS_PER_ACTION) break;
            }
        }
        if (clean.isEmpty()) extras.remove(translationKey);
        else extras.put(translationKey, clean);
    }

    public void clearAll() {
        extras.clear();
    }
}
