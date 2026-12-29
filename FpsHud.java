package dev.lumen.client.hud.modules;

import dev.lumen.client.hud.FpsTracker;
import dev.lumen.client.hud.HudModule;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Frame rate with a rolling average and an accent bar. */
public final class FpsHud extends HudModule {
    public FpsHud() {
        super("fps", "FPS Counter", "Frame rate with an average", true);
    }

    @Override
    public float[] render(DrawContext context, int screenWidth, int screenHeight) {
        placeIfNeeded(defaultX(), defaultY());

        String value = FpsTracker.raw() + " FPS";
        String detail = "avg " + FpsTracker.average();
        float width = PADDING * 2.0F + Render2D.textWidth(value);
        float height = PADDING * 2.0F + 20.0F;
        measure(width, height);

        float textX = x() + PADDING;
        float textY = y() + PADDING;
        Render2D.text(context, value, Math.round(textX), Math.round(textY), Theme.TEXT);
        Render2D.text(context, detail, Math.round(textX), Math.round(textY) + 10, Theme.TEXT_MUTED);

        int peak = Math.max(1, FpsTracker.peak());
        float barWidth = (width - PADDING * 2.0F) * Math.min(1.0F, FpsTracker.raw() / (float) peak);
        Render2D.roundRect(context, x() + PADDING, y() + height - PADDING - 2.0F, width - PADDING * 2.0F,
                2.0F, 1.0F, Theme.fade(Theme.TEXT_MUTED, 0.35F));
        Render2D.roundRect(context, x() + PADDING, y() + height - PADDING - 2.0F, barWidth, 2.0F, 1.0F,
                Theme.ACCENT);
        return new float[]{x(), y(), width, height};
    }

    @Override
    public void tick(MinecraftClient client) {
        FpsTracker.onTick(client.getCurrentFps());
    }
}
