package dev.lumen.client.mixin;

import dev.lumen.client.LumenClient;
import dev.lumen.client.module.modules.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    /** Smooth zoom: the returned FOV eases towards the zoomed value while the key is held. */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void lumen$zoomFov(Camera camera, float tickDelta, boolean changingFov,
                               CallbackInfoReturnable<Float> info) {
        ZoomModule zoom = LumenClient.modules().zoom();
        if (zoom == null || !zoom.isEnabled()) {
            return;
        }
        float fov = zoom.applyFov(info.getReturnValueF());
        if (fov != info.getReturnValueF()) {
            info.setReturnValue(fov);
        }
    }
}
