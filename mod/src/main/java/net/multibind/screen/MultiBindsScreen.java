package net.multibind.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.multibind.MultiBindConfig;
import net.multibind.MultiBindManager;
import net.multibind.MultiBindMod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The "Extra Binds..." editor screen.
 *
 * Layout: a simple scrollable list of rows, one per keybind. Each row shows:
 *   [Action name]  [Primary key (read-only)]  [ Alt 1 ]  [ Alt 2 ]
 *
 * Click an Alt slot → next key press is captured into that slot.
 * Press ESC while capturing → clears the slot.
 *
 * On "Done": persists the config to disk and re-applies extras.
 */
public class MultiBindsScreen extends Screen {
    private static final int ROW_HEIGHT = 22;
    private static final int SIDE_PAD = 20;
    private static final int TOP_PAD = 40;
    private static final int BOTTOM_PAD = 34;

    private final Screen parent;
    private final List<KeyBinding> bindings = new ArrayList<>();

    /** Slot index being captured (0 or 1), or -1 if none. */
    private int capturingRow = -1;
    private int capturingSlot = -1;

    /** Editable copy of extras: [row][slot] → translation key or null. */
    private String[][] rowExtras;

    private int scroll = 0;

    public MultiBindsScreen(Screen parent) {
        super(Text.translatable("multibind.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        bindings.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.options != null && client.options.allKeys != null) {
            bindings.addAll(Arrays.asList(client.options.allKeys));
        }
        // Snapshot current extras so we edit locally and only commit on Done.
        rowExtras = new String[bindings.size()][MultiBindMod.EXTRAS_PER_ACTION];
        MultiBindConfig cfg = MultiBindMod.config();
        for (int i = 0; i < bindings.size(); i++) {
            List<String> ex = cfg.getExtras(bindings.get(i).getTranslationKey());
            for (int j = 0; j < MultiBindMod.EXTRAS_PER_ACTION; j++) {
                rowExtras[i][j] = j < ex.size() ? ex.get(j) : null;
            }
        }

        int bottomY = height - 26;

        addDrawableChild(
            ButtonWidget.builder(Text.translatable("multibind.button.reset_all"),
                b -> {
                    for (int i = 0; i < rowExtras.length; i++) {
                        Arrays.fill(rowExtras[i], null);
                    }
                    capturingRow = -1;
                    capturingSlot = -1;
                })
                .dimensions(SIDE_PAD, bottomY, 150, 20).build()
        );

        addDrawableChild(
            ButtonWidget.builder(Text.translatable("multibind.button.done"), b -> commitAndClose())
                .dimensions(width - SIDE_PAD - 100, bottomY, 100, 20).build()
        );
    }

    private void commitAndClose() {
        MultiBindConfig cfg = MultiBindMod.config();
        for (int i = 0; i < bindings.size(); i++) {
            List<String> list = new ArrayList<>();
            for (String s : rowExtras[i]) {
                if (s != null && !s.isBlank()) list.add(s);
            }
            cfg.setExtras(bindings.get(i).getTranslationKey(), list);
        }
        cfg.save();
        MultiBindManager.refresh();
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void close() {
        // Treat window close as commit (matches vanilla controls-screen behavior).
        commitAndClose();
    }

    // ---------- Row layout math ----------

    private int listTop() { return TOP_PAD; }
    private int listBottom() { return height - BOTTOM_PAD; }
    private int visibleRows() { return Math.max(1, (listBottom() - listTop()) / ROW_HEIGHT); }

    private int actionColX() { return SIDE_PAD; }
    private int primaryColX() { return width / 2 - 90; }
    private int alt1ColX() { return width / 2 + 10; }
    private int alt2ColX() { return width / 2 + 120; }
    private int slotWidth() { return 100; }

    // ---------- Rendering ----------

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        // Title
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);

        // Column headers
        int hy = TOP_PAD - 14;
        int headerColor = 0xFFBBBBBB;
        ctx.drawTextWithShadow(textRenderer, Text.translatable("multibind.column.action"), actionColX(), hy, headerColor);
        ctx.drawTextWithShadow(textRenderer, Text.translatable("multibind.column.primary"), primaryColX(), hy, headerColor);
        ctx.drawTextWithShadow(textRenderer, Text.translatable("multibind.column.alt1"), alt1ColX(), hy, headerColor);
        ctx.drawTextWithShadow(textRenderer, Text.translatable("multibind.column.alt2"), alt2ColX(), hy, headerColor);

        int rows = visibleRows();
        int maxScroll = Math.max(0, bindings.size() - rows);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;

        for (int i = 0; i < rows && (scroll + i) < bindings.size(); i++) {
            int row = scroll + i;
            int y = listTop() + i * ROW_HEIGHT;
            renderRow(ctx, row, y, mouseX, mouseY);
        }

        // Simple scroll indicator
        if (maxScroll > 0) {
            int trackX = width - 6;
            ctx.fill(trackX, listTop(), trackX + 2, listBottom(), 0x33FFFFFF);
            int thumbH = Math.max(10, (listBottom() - listTop()) * rows / bindings.size());
            int thumbY = listTop() + (listBottom() - listTop() - thumbH) * scroll / maxScroll;
            ctx.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, 0xFFFFFFFF);
        }

        // Hint when capturing
        if (capturingRow >= 0) {
            ctx.drawCenteredTextWithShadow(
                textRenderer, Text.translatable("multibind.hint.clear"),
                width / 2, height - BOTTOM_PAD - 12, 0xFFAAAAAA);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderRow(DrawContext ctx, int row, int y, int mouseX, int mouseY) {
        KeyBinding kb = bindings.get(row);

        // Row background stripe
        int bg = (row % 2 == 0) ? 0x22FFFFFF : 0x11FFFFFF;
        ctx.fill(SIDE_PAD - 4, y - 2, width - SIDE_PAD + 4, y + ROW_HEIGHT - 4, bg);

        // Action name (localized)
        ctx.drawTextWithShadow(textRenderer, Text.translatable(kb.getTranslationKey()), actionColX(), y + 6, 0xFFFFFFFF);

        // Primary (read-only)
        InputUtil.Key primary = kb.getDefaultKey();
        try {
            // In snapshots the accessor is `getBoundKey()` — fall back to reflection-lite via bound-key text.
            primary = kb.getBoundKeyTranslationKey() == null ? primary : InputUtil.fromTranslationKey(kb.getBoundKeyTranslationKey());
        } catch (Throwable ignored) {}
        drawSlot(ctx, primaryColX(), y, slotWidth(), primary == null ? "—" : primary.getLocalizedText().getString(), false, mouseX, mouseY, -1, -1);

        // Alt slots
        for (int slot = 0; slot < MultiBindMod.EXTRAS_PER_ACTION; slot++) {
            int col = slot == 0 ? alt1ColX() : alt2ColX();
            String raw = rowExtras[row][slot];
            String label;
            boolean active = (capturingRow == row && capturingSlot == slot);
            if (active) {
                label = Text.translatable("multibind.slot.press").getString();
            } else if (raw == null) {
                label = Text.translatable("multibind.slot.empty").getString();
            } else {
                try {
                    label = InputUtil.fromTranslationKey(raw).getLocalizedText().getString();
                } catch (Exception e) {
                    label = raw;
                }
            }
            drawSlot(ctx, col, y, slotWidth(), label, true, mouseX, mouseY, row, slot);
        }
    }

    private void drawSlot(DrawContext ctx, int x, int y, int w, String label,
                          boolean interactive, int mouseX, int mouseY, int row, int slot) {
        boolean hovered = interactive && isInside(mouseX, mouseY, x, y, w, 18);
        boolean active = row == capturingRow && slot == capturingSlot && slot >= 0;

        int border = active ? 0xFFFFFF55 : hovered ? 0xFFFFFFFF : 0xFF666666;
        int fill = active ? 0x66FFFF66 : hovered ? 0x44FFFFFF : 0x22000000;

        ctx.fill(x, y, x + w, y + 18, fill);
        ctx.drawBorder(x, y, w, 18, border);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + 5, active ? 0xFFFFFF88 : 0xFFFFFFFF);
    }

    private boolean isInside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ---------- Input ----------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // If capture is armed, any click first tries to hit another slot (re-arm).
        // If it misses all slots, the click itself is captured as a mouse button.
        int rows = visibleRows();
        for (int i = 0; i < rows && (scroll + i) < bindings.size(); i++) {
            int row = scroll + i;
            int y = listTop() + i * ROW_HEIGHT;
            for (int slot = 0; slot < MultiBindMod.EXTRAS_PER_ACTION; slot++) {
                int x = slot == 0 ? alt1ColX() : alt2ColX();
                if (isInside((int) mouseX, (int) mouseY, x, y, slotWidth(), 18)) {
                    capturingRow = row;
                    capturingSlot = slot;
                    return true;
                }
            }
        }

        if (capturingRow >= 0) {
            InputUtil.Key key = InputUtil.Type.MOUSE.createFromCode(button);
            assignSlot(capturingRow, capturingSlot, key);
            capturingRow = -1;
            capturingSlot = -1;
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        scroll -= (int) Math.signum(v);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (capturingRow >= 0) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                rowExtras[capturingRow][capturingSlot] = null;
            } else {
                InputUtil.Key key = InputUtil.fromKeyCode(keyCode, scanCode);
                assignSlot(capturingRow, capturingSlot, key);
            }
            capturingRow = -1;
            capturingSlot = -1;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    /** Assigns a key (keyboard or mouse) to a slot, de-duping across the same row. */
    private void assignSlot(int row, int slot, InputUtil.Key key) {
        if (key == null || key == InputUtil.UNKNOWN_KEY) {
            rowExtras[row][slot] = null;
            return;
        }
        String tk = key.getTranslationKey();
        for (int s = 0; s < MultiBindMod.EXTRAS_PER_ACTION; s++) {
            if (s != slot && tk.equals(rowExtras[row][s])) rowExtras[row][s] = null;
        }
        rowExtras[row][slot] = tk;
    }

    @Override
    public boolean shouldPause() { return false; }
}
