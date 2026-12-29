package dev.lumen.client.hud.modules;

import dev.lumen.client.hud.HudModule;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/** Server latency of the local player. */
public final class PingHud extends HudModule {
    public PingHud() {
        super("ping", "Ping", "Latency to the current server", true);
    }

    @Override
    public float[] render(DrawContext context, int screenWidth, int screenHeight) {
        placeIfNeeded(screenWidth - 90.0F, defaultY());

        MinecraftClient client = MinecraftClient.getInstance();
        int ping = latency(client);
        String value = ping < 0 ? "-- ms" : ping + " ms";
        float width = PADDING * 2.0F + Math.max(Render2D.textWidth(value), Render2D.textWidth("Latency"));
        float height = PADDING * 2.0F + 20.0F;
        measure(width, height);

        float textX = x() + PADDING;
        float textY = y() + PADDING;
        Render2D.text(context, "Latency", Math.round(textX), Math.round(textY), Theme.TEXT_MUTED);
        Render2D.text(context, value, Math.round(textX), Math.round(textY) + 10, pingColor(ping));

        float barWidth = width - PADDING * 2.0F;
        float filled = ping < 0 ? 0.0F : barWidth * Math.min(1.0F, ping / 300.0F);
        Render2D.roundRect(context, x() + PADDING, y() + height - PADDING - 2.0F, barWidth, 2.0F, 1.0F,
                Theme.fade(Theme.TEXT_MUTED, 0.35F));
        Render2D.roundRect(context, x() + PADDING, y() + height - PADDING - 2.0F, filled, 2.0F, 1.0F,
                pingColor(ping));
        return new float[]{x(), y(), width, height};
    }

    private static int latency(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) {
            return -1;
        }
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? -1 : entry.getLatency();
    }

    private static int pingColor(int ping) {
        if (ping < 0) {
            return Theme.TEXT_MUTED;
        }
        if (ping < 60) {
            return 0xFF4ADE80;
        }
        if (ping < 150) {
            return 0xFFFACC15;
        }
        return 0xFFF87171;
    }
}
