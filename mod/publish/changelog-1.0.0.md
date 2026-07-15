# MultiBind 1.0.0 — Initial release

## Added
- Up to 3 keys per action (1 primary + 2 extras) for every vanilla keybind.
- "Extra Binds..." button injected at the bottom of the vanilla Controls → Key Binds screen.
- Editor screen with per-action Alt 1 / Alt 2 slots. Supports keyboard keys and mouse buttons.
- Persistent config at `config/multibind.json`.
- Reset-all button in the editor.

## Compatibility
- Built and tested against **Minecraft 26.3 Snapshot 1** ("Dappled Forest").
- Requires Fabric Loader 0.16+ and Fabric API 0.149.3+26.3 or newer.
- Client-only — safe on any server.

## Known limitations
- No modifier-key support yet (e.g., you can't yet bind "Shift+F" as one input). Planned for 1.1.
- Reset is all-or-nothing; per-row reset is coming in 1.1.
