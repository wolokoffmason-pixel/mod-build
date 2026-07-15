# Icon spec (128×128 PNG)

Modrinth icons render as a **rounded square**, tiny. Keep the design chunky and readable at 32×32.

## Concept

Two overlapping keyboard keycaps ("F" and "M") on a solid warm background — communicates "multiple keys, one thing".

## Prompt (paste into any image generator — Midjourney, DALL·E, Nano Banana, etc.)

> A minimalist app icon: two overlapping physical keyboard keycaps, one showing the letter "F" and the other showing the letter "M". Chunky, isometric, hand-drawn style with a subtle shadow beneath each key. Solid muted background: warm terracotta orange (#D97742). Sharp outlines, high contrast. Flat vector illustration, no gradient. 1:1 square composition, keys centered, plenty of padding around them. Style: modern indie-game icon.

## If you'd rather draw it yourself in Figma / Aseprite

- Canvas: 128×128px, no rounded corners (Modrinth adds those).
- Background: solid `#D97742` (warm orange) OR solid `#0C0C0C` (deep charcoal).
- Two 60×60 rounded-rect keycaps, stacked with ~15px offset (top one to the upper-right).
- Letters `F` and `M` in a bold sans-serif (IBM Plex Sans Bold or JetBrains Mono Bold, 32pt), centered on each cap.
- Cap color: soft off-white `#F0EEE8`, drop shadow `#00000033` at 4px offset.
- Export as PNG-24, no transparency.

## Banner (optional, for the top of the Modrinth page)

Modrinth doesn't have a project banner slot, but the first **gallery image** shows large. Recommended:

- 1920×540 PNG.
- Left half: title "MultiBind" in EB Garamond 120pt + subtitle "3 keys, 1 action" in IBM Plex Sans 40pt.
- Right half: a screenshot of the "Extra Binds..." editor screen with 3 rows visible, extras filled.
- Background: same warm orange or charcoal as the icon.
