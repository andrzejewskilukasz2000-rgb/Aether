package dev.lumen.client.hud;

import dev.lumen.client.LumenClient;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Renders every enabled HUD module, or the editor hints while the editor is open. */
public final class HudRenderer {
    private HudRenderer() {
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        for (HudModule module : LumenClient.modules().hud()) {
            if (!module.isEnabled()) {
                continue;
            }
            float[] bounds = module.render(context, screenWidth, screenHeight);
            if (bounds.length >= 4) {
                Render2D.roundRect(context, bounds[0], bounds[1], bounds[2], bounds[3], 3.0F,
                        Theme.HUD_BACKGROUND);
            }
        }
    }
}
