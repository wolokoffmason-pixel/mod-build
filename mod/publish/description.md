# MultiBind

**Bind up to 3 different keys to the same action.**

Ever wanted *Attack* on both the left mouse button **and** a keyboard key so you can spam-click without wearing out your mouse? Or Jump on both `Space` and your side mouse button? MultiBind lets you do that for every vanilla keybind — no compromises, no conflicts, no server-side install.

---

## Features

- 🔑 **Up to 3 keys per action** — 1 primary (managed by the vanilla Controls screen) plus 2 extra slots.
- 🎮 **Works with every vanilla keybind** — Attack, Use, Jump, Sneak, Sprint, Drop, Hotbar 1-9, Inventory, Chat, everything.
- 🖱 **Keyboard *and* mouse buttons** — assign any GLFW key or mouse button to an extra slot.
- 🧩 **Extends the vanilla Controls screen** — a new "Extra Binds..." button appears at the bottom of Options → Controls → Key Binds. No separate menu app, no side mod menu required.
- 💾 **Persistent** — extras are saved to `config/multibind.json` and survive across launches.
- 🌐 **100% client-side** — safe on any server, no protocol changes, no network hooks.

## How to use

1. Install the mod (and Fabric API) into your `mods/` folder.
2. Launch Minecraft.
3. Open **Options → Controls → Key Binds**.
4. At the bottom of that screen, click **"Extra Binds..."**.
5. Each action has two extra slots (Alt 1, Alt 2). Click a slot → press any key or mouse button → it's captured.
6. To clear a slot: click it and press `ESC`.
7. Click **Done** to save.

Your primary binding is still managed from the normal Controls screen — MultiBind only handles the extras.

## Compatibility

| Item | Version |
|---|---|
| Minecraft | 26.3 Snapshot 1 ("Dappled Forest") |
| Loader | Fabric ≥ 0.16 |
| Fabric API | 0.149.3+26.3 or newer |
| Java | 21+ |

Should work with most other client mods. If another mod inserts custom keybinds, they'll show up in the editor list automatically — MultiBind reads from the same `options.allKeys` array Minecraft itself uses.

## Not compatible with

- Mods that also rewrite `KEY_TO_BINDINGS` at runtime. If you use one and see extras not firing, disable that mod and re-launch — MultiBind reapplies on client start.

## FAQ

**Q: Will this work in multiplayer?**
Yes. It's client-only. Servers can't tell you have it.

**Q: Can I bind a modifier key (Shift+F)?**
Not in 1.0.0. Planned for 1.1.

**Q: What happens if I bind an extra to a key that another action already uses as its primary?**
MultiBind detects the conflict and skips that assignment. You'll see a message in `latest.log` explaining which extra was ignored and why. Move the conflicting primary in the vanilla Controls screen first, then re-add the extra.

**Q: Where's the config file?**
`.minecraft/config/multibind.json`. Safe to hand-edit if you know what you're doing.

## Support

- Bug reports: open an issue on the GitHub repo (link in sidebar) or drop a comment on this Modrinth page.
- Include your `.minecraft/logs/latest.log` if it's a runtime issue.

## License

MIT — do whatever you want with the source. Attribution appreciated but not required.
