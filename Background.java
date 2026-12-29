package dev.lumen.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** The shared look of every Lumen screen: dark gradient with two accent glows. */
public final class Background {
    private Background() {
    }

    public static void render(DrawContext context) {
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if (screen == null) {
            return;
        }
        int width = screen.width;
        int height = screen.height;
        context.fillGradient(0, 0, width, height, Theme.BACKGROUND_TOP, Theme.BACKGROUND_BOTTOM);
        Render2D.glow(context, width * 0.22F, height * 0.18F, height * 0.55F, 0x2E38BDF8);
        Render2D.glow(context, width * 0.82F, height * 0.78F, height * 0.50F, 0x2A0EA5E9);
    }
}
