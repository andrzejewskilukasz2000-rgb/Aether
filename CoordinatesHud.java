package dev.lumen.client.hud.modules;

import dev.lumen.client.hud.HudModule;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;

/** Position, facing direction and the Overworld/Nether conversion. */
public final class CoordinatesHud extends HudModule {
    public CoordinatesHud() {
        super("coordinates", "Coordinates", "Position, facing and nether coords", true);
    }

    @Override
    public float[] render(DrawContext context, int screenWidth, int screenHeight) {
        placeIfNeeded(4.0F, screenHeight - 62.0F);

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            measure(40.0F, 14.0F);
            return new float[]{x(), y(), width(), height()};
        }

        BlockPos pos = player.getBlockPos();
        String line1 = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        String line2 = "facing " + player.getHorizontalFacing().getName().toUpperCase();
        String line3 = "nether " + (pos.getX() / 8) + " " + (pos.getZ() / 8);
        float width = PADDING * 2.0F + Math.max(Render2D.textWidth(line1),
                Math.max(Render2D.textWidth(line2), Render2D.textWidth(line3)));
        float height = PADDING * 2.0F + 30.0F;
        measure(width, height);

        float textX = x() + PADDING;
        float textY = y() + PADDING;
        Render2D.text(context, line1, Math.round(textX), Math.round(textY), Theme.TEXT);
        Render2D.text(context, line2, Math.round(textX), Math.round(textY) + 10, Theme.TEXT_MUTED);
        Render2D.text(context, line3, Math.round(textX), Math.round(textY) + 20, Theme.fade(Theme.ACCENT, 0.85F));
        return new float[]{x(), y(), width, height};
    }
}
