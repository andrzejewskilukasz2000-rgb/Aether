package dev.lumen.client.mixin;

import dev.lumen.client.LumenClient;
import dev.lumen.client.module.modules.ZoomModule;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Mouse.class)
public abstract class MouseMixin {
    /** Camera smoothing while zoomed: spreads each mouse delta over several frames. */
    @ModifyVariable(method = "updateMouse", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private double lumen$smoothCursorX(double delta) {
        ZoomModule zoom = LumenClient.modules().zoom();
        return zoom != null && zoom.isEnabled() ? zoom.smoothHorizontal(delta) : delta;
    }

    @ModifyVariable(method = "updateMouse", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private double lumen$smoothCursorY(double delta) {
        ZoomModule zoom = LumenClient.modules().zoom();
        return zoom != null && zoom.isEnabled() ? zoom.smoothVertical(delta) : delta;
    }
}
