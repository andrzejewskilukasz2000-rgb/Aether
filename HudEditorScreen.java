package dev.lumen.client.gui;

import dev.lumen.client.LumenClient;
import dev.lumen.client.hud.HudModule;
import dev.lumen.client.render.Background;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Drag HUD elements with the mouse; positions are saved on release. */
public final class HudEditorScreen extends Screen {
    private HudModule dragging;
    private float grabX;
    private float grabY;

    public HudEditorScreen() {
        super(Text.literal("Lumen HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Background.render(context);
        Render2D.centeredText(context, "HUD EDITOR", width / 2, height / 2 - 60, Theme.TEXT);
        Render2D.centeredText(context, "Drag an element, then press Escape to save", width / 2, height / 2 - 46,
                Theme.TEXT_MUTED);

        for (HudModule module : LumenClient.modules().hud()) {
            if (!module.isEnabled()) {
                continue;
            }
            boolean hovered = module.isHovered(mouseX, mouseY);
            Render2D.outline(context, module.x() - 2.0F, module.y() - 2.0F, module.width() + 4.0F,
                    module.height() + 4.0F, 4.0F, 1.0F,
                    Theme.fade(Theme.ACCENT, module == dragging ? 0.9F : hovered ? 0.6F : 0.2F));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<HudModule> modules = LumenClient.modules().hud();
            for (int index = modules.size() - 1; index >= 0; index--) {
                HudModule module = modules.get(index);
                if (module.isEnabled() && module.isHovered(mouseX, mouseY)) {
                    dragging = module;
                    grabX = (float) mouseX - module.x();
                    grabY = (float) mouseY - module.y();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging != null) {
            dragging.setPosition((float) mouseX - grabX, (float) mouseY - grabY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null) {
            dev.lumen.client.config.ConfigManager.save(LumenClient.modules());
            dragging = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
