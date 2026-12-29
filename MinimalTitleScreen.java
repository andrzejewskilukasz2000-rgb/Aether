package dev.lumen.client.gui;

import dev.lumen.client.LumenClient;
import dev.lumen.client.render.Background;
import dev.lumen.client.render.Easing;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.SmoothValue;
import dev.lumen.client.render.Theme;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Minimal main menu: your own dark background, one column of buttons, no panorama. */
public final class MinimalTitleScreen extends Screen {
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 24;
    private static final int BUTTON_GAP = 8;

    private final SmoothValue intro = new SmoothValue(0.0F, 6.0F);

    public MinimalTitleScreen() {
        super(Text.literal("Lumen Client"));
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int startY = height / 2 - 12;
        addDrawableChild(new LumenButton(centerX - BUTTON_WIDTH / 2, startY, BUTTON_WIDTH, BUTTON_HEIGHT,
                Text.literal("Singleplayer"), () -> {
                    if (client != null) {
                        client.setScreen(new SelectWorldScreen(this));
                    }
                }));
        addDrawableChild(new LumenButton(centerX - BUTTON_WIDTH / 2, startY + (BUTTON_HEIGHT + BUTTON_GAP),
                BUTTON_WIDTH, BUTTON_HEIGHT, Text.literal("Multiplayer"), () -> {
                    if (client != null) {
                        client.setScreen(client.options.skipMultiplayerWarning
                                ? new MultiplayerScreen(this)
                                : new MultiplayerScreen(this));
                    }
                }));
        addDrawableChild(new LumenButton(centerX - BUTTON_WIDTH / 2, startY + (BUTTON_HEIGHT + BUTTON_GAP) * 2,
                BUTTON_WIDTH, BUTTON_HEIGHT, Text.literal("Settings"), () -> {
                    if (client != null) {
                        client.setScreen(new OptionsScreen(this, client.options));
                    }
                }));
        addDrawableChild(new LumenButton(centerX - BUTTON_WIDTH / 2, startY + (BUTTON_HEIGHT + BUTTON_GAP) * 3,
                BUTTON_WIDTH, BUTTON_HEIGHT, Text.literal("Quit"), () -> {
                    if (client != null) {
                        client.scheduleStop();
                    }
                }));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float progress = intro.update(1.0F);
        Background.render(context);

        int centerX = width / 2;
        int titleY = Math.round(Easing.lerp(height * 0.5F - 96.0F, height * 0.5F - 88.0F,
                Easing.outCubic(progress)));
        Render2D.centeredText(context, "LUMEN", centerX, titleY, Theme.fade(Theme.TEXT, progress));
        Render2D.centeredText(context, "minimal 1.21.4 client", centerX, titleY + 14,
                Theme.fade(Theme.ACCENT, progress * 0.9F));

        super.render(context, mouseX, mouseY, delta);

        String version = "Minecraft " + SharedConstants.getGameVersion().getName() + "  |  Fabric";
        Render2D.centeredText(context, version, centerX, height - 24,
                Theme.fade(Theme.TEXT_MUTED, progress * 0.8F));
        Render2D.centeredText(context, "ClickGUI: Right Shift", width - 70, height - 12,
                Theme.fade(Theme.TEXT_MUTED, progress * 0.5F));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** Static helper so screens can check whether the custom menu is active. */
    public static boolean active() {
        return LumenClient.modules().customMenu().isEnabled();
    }
}
