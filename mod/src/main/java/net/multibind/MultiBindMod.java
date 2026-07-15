package net.multibind;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.option.KeyBindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.multibind.screen.MultiBindsScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entry point.
 *
 * On client start:
 *   1. Load persisted extras from {@code config/multibind.json}.
 *   2. Apply them into Minecraft's key→binding map so they fire ingame.
 *
 * On screen open:
 *   3. If the vanilla {@link KeyBindsScreen} opens, inject an "Extra Binds..."
 *      button at the bottom that opens {@link MultiBindsScreen}.
 */
public final class MultiBindMod implements ClientModInitializer {
    public static final String MOD_ID = "multibind";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Max total binds per action, including the primary. */
    public static final int MAX_BINDS_PER_ACTION = 3;
    /** Extras per action (MAX_BINDS_PER_ACTION - 1 primary). */
    public static final int EXTRAS_PER_ACTION = MAX_BINDS_PER_ACTION - 1;

    private static MultiBindConfig config;

    public static MultiBindConfig config() {
        return config;
    }

    @Override
    public void onInitializeClient() {
        config = MultiBindConfig.load();

        // Apply extras once the client is fully started (options are loaded then).
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            MultiBindManager.applyAll(client);
            LOGGER.info("[MultiBind] Applied extras from config.");
        });

        // Inject our button into the vanilla KeyBinds screen when it opens.
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof KeyBindsScreen)) return;

            int btnW = 150;
            int btnH = 20;
            // Bottom-left corner of the screen, offset a bit up from the Done button row.
            int x = 8;
            int y = h - 28;

            ButtonWidget button = ButtonWidget.builder(
                    Text.translatable("multibind.button.extras"),
                    b -> client.setScreen(new MultiBindsScreen(screen))
            ).dimensions(x, y, btnW, btnH).build();

            net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(button);
        });
    }
}
