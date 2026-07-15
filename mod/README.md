# MultiBind

A Fabric client mod for **Minecraft 26.3 "Dappled Forest" Snapshot 1** that lets you bind **up to 3 different keys** to the same action.

Example: bind *Attack* to both **Left Mouse** AND **F** AND **Numpad 0** — any of them fires the action.

---

## Features

- **3 keybinds per action** (1 primary + 2 extras).
- Works with **every vanilla keybind** (Attack, Use, Jump, Sneak, Sprint, Hotbar 1-9, etc.). Extras can be added for mod-registered keybinds too.
- Extends the vanilla **Options → Controls → Key Binds** screen with an **"Extra Binds..."** button that opens a full multi-bind editor.
- Extras are saved to `.minecraft/config/multibind.json` and persist across sessions.
- Zero effect on servers — this is a pure client-side mod.

## Requirements

- **Minecraft**: `26.3-snapshot-1`
- **Fabric Loader**: `0.16+`
- **Fabric API**: `0.149.3+26.3` (or newer)
- **Java**: `21+`

## How to build

You need Java 21+ and internet access.

```bash
cd /path/to/mod
./gradlew build      # Linux / macOS
# or
gradlew.bat build    # Windows
```

The compiled `.jar` will be at:
```
build/libs/multibind-1.0.0.jar
```

Drop it (plus Fabric API) into your `.minecraft/mods/` folder.

> **Note**: If the snapshot version, Yarn mappings, or Fabric API version have moved since I wrote this, edit `gradle.properties` first. Latest versions are on:
> - Minecraft version: https://www.minecraft.net/en-us/download/server/snapshot
> - Yarn / Loader: https://fabricmc.net/develop/
> - Fabric API: https://modrinth.com/mod/fabric-api/versions

## How to use in-game

1. Open **Options → Controls → Key Binds** as normal.
2. At the bottom of that screen you'll see a new **"Extra Binds..."** button.
3. In the editor, each action shows its primary key (read-only, edit it in the vanilla screen) and two **extra slots**.
4. Click a slot, press any key/mouse button, done. Click again and press `ESC` to clear.

## Files

- `src/main/java/net/multibind/MultiBindMod.java` — mod entry point.
- `src/main/java/net/multibind/MultiBindManager.java` — registers extras into Minecraft's key→binding map.
- `src/main/java/net/multibind/MultiBindConfig.java` — JSON persistence.
- `src/main/java/net/multibind/screen/MultiBindsScreen.java` — editor screen.
- `src/main/java/net/multibind/mixin/KeyBindingMixin.java` — makes `matchesKey`/`matchesMouse` also match extras (so vanilla conflict detection sees them).

## Snapshot fragility — read this

Because 26.3 snapshots ship weekly and refactor internal class names, the mod may fail to build until the Yarn team ships mappings for the exact snapshot you're on. Fixes:

1. **Build fails with "cannot find symbol KeyBindsScreen"** → In 1.20+ Yarn the class is `net.minecraft.client.gui.screen.option.KeyBindsScreen`. If it's been renamed, update `MultiBindMod.java`'s screen-detection check.
2. **`KEY_TO_BINDINGS` field access fails** → It's a private static field on `net.minecraft.client.option.KeyBinding`. Confirm it still exists in the current mappings; if the name changed, update `KeyBindingAccessor.java`.
3. **Mixin refmap warnings on load** → Usually harmless if the class name still matches Yarn mappings.
