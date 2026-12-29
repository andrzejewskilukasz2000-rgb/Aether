package dev.lumen.client.hud.modules;

import dev.lumen.client.hud.HudModule;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.SmoothValue;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * WASD, mouse buttons and space. Keys fade in and out instead of snapping, and use the physical
 * GLFW state so a key that vanilla also binds still lights up.
 */
public final class KeystrokesHud extends HudModule {
    private static final int KEY_WIDTH = 16;
    private static final int KEY_HEIGHT = 16;
    private static final int GAP = 2;
    private final SmoothValue forward = new SmoothValue(0.0F, 18.0F);
    private final SmoothValue left = new SmoothValue(0.0F, 18.0F);
    private final SmoothValue back = new SmoothValue(0.0F, 18.0F);
    private final SmoothValue right = new SmoothValue(0.0F, 18.0F);
    private final SmoothValue jump = new SmoothValue(0.0F, 18.0F);
    private final SmoothValue attack = new SmoothValue(0.0F, 18.0F);
    private final SmoothValue use = new SmoothValue(0.0F, 18.0F);

    public KeystrokesHud() {
        super("keystrokes", "Keystrokes", "WASD, mouse and space with animation", true);
    }

    @Override
    public float[] render(DrawContext context, int screenWidth, int screenHeight) {
        placeIfNeeded(screenWidth - 108.0F, screenHeight - 62.0F);

        MinecraftClient client = MinecraftClient.getInstance();
        int width = KEY_WIDTH * 3 + GAP * 2 + PADDING * 2;
        int height = KEY_HEIGHT * 3 + GAP * 2 + PADDING * 2;
        measure(width, height);

        float w = forward.update(held(client, GLFW.GLFW_KEY_W) ? 1.0F : 0.0F);
        float a = left.update(held(client, GLFW.GLFW_KEY_A) ? 1.0F : 0.0F);
        float s = back.update(held(client, GLFW.GLFW_KEY_S) ? 1.0F : 0.0F);
        float d = right.update(held(client, GLFW.GLFW_KEY_D) ? 1.0F : 0.0F);
        float space = jump.update(held(client, GLFW.GLFW_KEY_SPACE) ? 1.0F : 0.0F);
        float lmb = attack.update(GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT)
                == GLFW.GLFW_PRESS ? 1.0F : 0.0F);
        float rmb = use.update(GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                == GLFW.GLFW_PRESS ? 1.0F : 0.0F);

        float originX = x() + PADDING;
        float originY = y() + PADDING;
        key(context, originX + KEY_WIDTH + GAP, originY, w, "W");
        key(context, originX, originY + KEY_HEIGHT + GAP, a, "A");
        key(context, originX + KEY_WIDTH + GAP, originY + KEY_HEIGHT + GAP, s, "S");
        key(context, originX + (KEY_WIDTH + GAP) * 2, originY + KEY_HEIGHT + GAP, d, "D");
        key(context, originX, originY + (KEY_HEIGHT + GAP) * 2, lmb, "LMB", KEY_WIDTH * 1.5F);
        key(context, originX + KEY_WIDTH * 1.5F + GAP, originY + (KEY_HEIGHT + GAP) * 2, rmb, "RMB", KEY_WIDTH * 1.5F);
        key(context, originX, originY + (KEY_HEIGHT + GAP) * 2 + KEY_HEIGHT + GAP, space,
                "SPACE", width - PADDING * 2.0F);

        return new float[]{x(), y(), width, height};
    }

    private void key(DrawContext context, float x, float y, float held, String label) {
        key(context, x, y, held, label, KEY_WIDTH);
    }

    private void key(DrawContext context, float x, float y, float held, String label, float width) {
        int fill = Theme.mix(Theme.CARD, Theme.ACCENT, held);
        Render2D.roundRect(context, x, y, width, KEY_HEIGHT, 4.0F, fill);
        Render2D.outline(context, x, y, width, KEY_HEIGHT, 4.0F, 1.0F,
                Theme.fade(Theme.ACCENT, 0.2F + 0.6F * held));
        Render2D.centeredText(context, label, Math.round(x + width / 2), Math.round(y + 5),
                Theme.mix(Theme.TEXT_MUTED, Theme.TEXT_DARK, held));
    }

    private static boolean held(MinecraftClient client, int key) {
        return InputUtil.isKeyPressed(client.getWindow().getHandle(), key);
    }
}
