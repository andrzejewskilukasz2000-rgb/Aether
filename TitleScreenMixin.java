package dev.lumen.client.mixin;

import dev.lumen.client.LumenClient;
import dev.lumen.client.gui.MinimalTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla title screen with the minimal one, unless a mod already replaced it
 * (ModMenu and similar) or the Custom Menu module is off.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void lumen$replaceWithMinimalMenu(CallbackInfo info) {
        MinecraftClient client = MinecraftClient.getInstance();
        TitleScreen title = (TitleScreen) (Object) this;
        if (!(client.currentScreen instanceof TitleScreen)) {
            return;
        }
        if (!LumenClient.modules().customMenu().isEnabled()) {
            return;
        }
        Screen replacement = new MinimalTitleScreen();
        client.setScreen(replacement);
        replacement.init(client, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
    }
}
