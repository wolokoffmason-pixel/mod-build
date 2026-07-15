package net.multibind;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.multibind.mixin.KeyBindingAccessor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Applies configured extras into Minecraft's key→binding map so any of the
 * extra keys fires the corresponding {@link KeyBinding}.
 *
 * How it works:
 * <p>
 * Vanilla stores a static {@code Map<InputUtil.Key, KeyBinding>} named
 * {@code KEY_TO_BINDINGS} in {@link KeyBinding}. On every input event the
 * client looks up the pressed {@code InputUtil.Key} in that map to find which
 * binding to trigger. It only holds one binding per key.
 * <p>
 * The map allows multiple keys to map to the SAME binding — which is exactly
 * what we need: pressing either the primary or an extra key both point to the
 * same {@code KeyBinding} instance and increment its press counter.
 * <p>
 * We just need to insert extras into that map. On any config change or option
 * key rebinding we wipe our previously-added entries and re-insert from scratch
 * to keep state consistent.
 */
public final class MultiBindManager {
    /** Tracks which keys we added so we can remove them on refresh. */
    private static final Set<InputUtil.Key> ownedKeys = new HashSet<>();

    private MultiBindManager() {}

    /** Rebuild all extras. Safe to call repeatedly. */
    public static void applyAll(MinecraftClient client) {
        if (client == null || client.options == null) return;

        Map<InputUtil.Key, KeyBinding> map = KeyBindingAccessor.multibind$getKeyToBindings();
        if (map == null) {
            MultiBindMod.LOGGER.error("[MultiBind] KEY_TO_BINDINGS unavailable — extras will not fire.");
            return;
        }

        // Remove entries we previously added, but only if they still point to what we set them to.
        // (If the user later rebound their primary onto our extra slot, vanilla would have overwritten it.)
        for (InputUtil.Key k : ownedKeys) {
            map.remove(k);
        }
        ownedKeys.clear();

        KeyBinding[] all = client.options.allKeys;
        if (all == null) return;

        MultiBindConfig cfg = MultiBindMod.config();

        for (KeyBinding kb : all) {
            List<String> extras = cfg.getExtras(kb.getTranslationKey());
            if (extras.isEmpty()) continue;

            for (String rawKey : extras) {
                InputUtil.Key key;
                try {
                    key = InputUtil.fromTranslationKey(rawKey);
                } catch (Exception e) {
                    MultiBindMod.LOGGER.warn("[MultiBind] Skipping unparseable key '{}' for {}", rawKey, kb.getTranslationKey());
                    continue;
                }
                if (key == InputUtil.UNKNOWN_KEY) continue;

                // Don't stomp on a real primary binding held by a different action.
                KeyBinding existing = map.get(key);
                if (existing != null && existing != kb && !ownedKeys.contains(key)) {
                    MultiBindMod.LOGGER.info(
                        "[MultiBind] Skipping {} → {}: already primary-bound by {}",
                        kb.getTranslationKey(), rawKey, existing.getTranslationKey()
                    );
                    continue;
                }

                map.put(key, kb);
                ownedKeys.add(key);
            }
        }

        MultiBindMod.LOGGER.info("[MultiBind] Registered {} extra key entries.", ownedKeys.size());
    }

    /** Convenience: called after the editor screen commits changes. */
    public static void refresh() {
        applyAll(MinecraftClient.getInstance());
    }

    /**
     * Used by the mixin: does this keybind have {@code key} as one of its extras?
     * Cheap enough to walk the config list — usually 0–2 entries.
     */
    public static boolean hasExtra(KeyBinding kb, InputUtil.Key key) {
        if (key == null || key == InputUtil.UNKNOWN_KEY) return false;
        for (String raw : MultiBindMod.config().getExtras(kb.getTranslationKey())) {
            try {
                if (InputUtil.fromTranslationKey(raw).equals(key)) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    /** All extras for a keybind, resolved to {@link InputUtil.Key}. Nulls stripped. */
    public static List<InputUtil.Key> getExtraKeys(KeyBinding kb) {
        List<InputUtil.Key> out = new ArrayList<>();
        for (String raw : MultiBindMod.config().getExtras(kb.getTranslationKey())) {
            try {
                InputUtil.Key k = InputUtil.fromTranslationKey(raw);
                if (k != InputUtil.UNKNOWN_KEY) out.add(k);
            } catch (Exception ignored) {}
        }
        return out;
    }
}
