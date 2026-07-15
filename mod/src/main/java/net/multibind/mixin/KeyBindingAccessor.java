package net.multibind.mixin;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * Exposes the private static {@code KEY_TO_BINDINGS} map so
 * {@link net.multibind.MultiBindManager} can add extras to it.
 *
 * If a future snapshot renames the field, update {@code @Accessor("KEY_TO_BINDINGS")}
 * to the new name.
 */
@Mixin(KeyBinding.class)
public interface KeyBindingAccessor {
    @Accessor("KEY_TO_BINDINGS")
    static Map<InputUtil.Key, KeyBinding> multibind$getKeyToBindings() {
        throw new AssertionError("Mixin failed to apply");
    }
}
