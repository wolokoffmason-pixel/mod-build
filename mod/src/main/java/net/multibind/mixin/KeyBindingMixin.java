package net.multibind.mixin;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.multibind.MultiBindManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the vanilla {@code matchesKey} / {@code matchesMouse} checks also return
 * {@code true} when the pressed key is one of this binding's <em>extras</em>.
 *
 * Why: press-detection actually flows through {@code KEY_TO_BINDINGS} (which
 * {@link MultiBindManager} populates), so extras already <b>fire</b> without any
 * mixin. But the controls screen and various tooltips call {@code matchesKey}
 * directly to decide "is this binding pressed?" — without this mixin, extras
 * wouldn't light up the row visually. Cheap and low-risk to add.
 */
@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin {

    @Inject(method = "matchesKey", at = @At("HEAD"), cancellable = true)
    private void multibind$matchesKey(int keyCode, int scanCode, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        if (keyCode == InputUtil.UNKNOWN_KEY.getCode()) return;

        InputUtil.Key pressed = InputUtil.fromKeyCode(keyCode, scanCode);
        if (MultiBindManager.hasExtra((KeyBinding) (Object) this, pressed)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "matchesMouse", at = @At("HEAD"), cancellable = true)
    private void multibind$matchesMouse(int code, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        InputUtil.Key pressed = InputUtil.Type.MOUSE.createFromCode(code);
        if (MultiBindManager.hasExtra((KeyBinding) (Object) this, pressed)) {
            cir.setReturnValue(true);
        }
    }
}
