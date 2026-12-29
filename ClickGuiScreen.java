package dev.lumen.client.gui;

import dev.lumen.client.LumenClient;
import dev.lumen.client.hud.HudModule;
import dev.lumen.client.module.Category;
import dev.lumen.client.module.Module;
import dev.lumen.client.render.Background;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.SmoothValue;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Minimal ClickGUI: sidebar with categories, one column of modules, no textures. */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 224;
    private static final int SIDEBAR_WIDTH = 96;
    private static final int HEADER_HEIGHT = 26;
    private static final int ROW_HEIGHT = 22;
    private static final int PADDING = 8;

    private final SmoothValue openAnimation = new SmoothValue(0.0F, 16.0F);
    private final SmoothValue scrollAnimation = new SmoothValue(0.0F, 18.0F);
    private Category category = Category.HUD;
    private double scroll;

    public ClickGuiScreen() {
        super(Text.literal("Lumen ClickGUI"));
        this.scrollAnimation.update((float) scroll);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float scale = openAnimation.update(1.0F);
        Background.render(context);

        int width = PANEL_WIDTH;
        int height = PANEL_HEIGHT;
        float panelWidth = width * scale;
        float panelHeight = height * scale;
        float panelX = (this.width - panelWidth) * 0.5F;
        float panelY = (this.height - panelHeight) * 0.5F;
        float alpha = scale;

        Render2D.roundRect(context, panelX - 1.0F, panelY - 1.0F, panelWidth + 2.0F, panelHeight + 2.0F, 9.0F,
                Theme.fade(Theme.BORDER, alpha));
        Render2D.roundRect(context, panelX, panelY, panelWidth, panelHeight, 8.0F, Theme.fade(Theme.PANEL, alpha));
        Render2D.roundRect(context, panelX, panelY, SIDEBAR_WIDTH, panelHeight, 8.0F, Theme.fade(Theme.SIDEBAR, alpha));
        Render2D.roundRect(context, panelX + SIDEBAR_WIDTH - 8.0F, panelY, 8.0F, panelHeight, 0.0F,
                Theme.fade(Theme.SIDEBAR, alpha));

        int contentX = Math.round(panelX + SIDEBAR_WIDTH + PADDING);
        int contentY = Math.round(panelY + HEADER_HEIGHT);
        int contentWidth = width - SIDEBAR_WIDTH - PADDING * 2;
        int contentHeight = height - HEADER_HEIGHT - PADDING;

        // Sidebar.
        Render2D.text(context, "LUMEN", Math.round(panelX) + PADDING, Math.round(panelY) + PADDING,
                Theme.fade(Theme.TEXT, alpha));
        Render2D.text(context, "v1.0.0", Math.round(panelX) + PADDING, Math.round(panelY) + PADDING + 11,
                Theme.fade(Theme.ACCENT, alpha));

        int tabY = Math.round(panelY) + 42;
        for (Category value : Category.values()) {
            boolean active = value == category;
            boolean hovered = isInside(mouseX, mouseY, panelX + 6.0F, tabY - 3.0F,
                    SIDEBAR_WIDTH - 12.0F, 16.0F, panelX, panelY, scale);
            if (active || hovered) {
                Render2D.roundRect(context, panelX + 6.0F, tabY - 3.0F, SIDEBAR_WIDTH - 12.0F, 16.0F, 5.0F,
                        Theme.fade(Theme.CARD_HOVER, alpha));
            }
            Render2D.text(context, value.title(), Math.round(panelX) + 12, tabY,
                    Theme.fade(active ? Theme.ACCENT : Theme.TEXT_MUTED, alpha));
            tabY += 20;
        }

        int footerY = Math.round(panelY + panelHeight) - PADDING - 18;
        Render2D.roundRect(context, panelX + 6.0F, footerY, SIDEBAR_WIDTH - 12.0F, 18.0F, 5.0F,
                Theme.fade(Theme.CARD, alpha));
        Render2D.centeredText(context, "HUD Editor", Math.round(panelX) + SIDEBAR_WIDTH / 2, footerY + 5,
                Theme.fade(Theme.TEXT_MUTED, alpha));

        Render2D.text(context, category.title(), contentX, Math.round(panelY) + PADDING, Theme.fade(Theme.TEXT, alpha));
        Render2D.text(context, "Right Shift to close", Math.round(panelX + panelWidth) - PADDING
                - Render2D.textWidth("Right Shift to close"), Math.round(panelY) + PADDING,
                Theme.fade(Theme.TEXT_MUTED, alpha * 0.8F));
        Render2D.roundRect(context, contentX, Math.round(panelY) + HEADER_HEIGHT - 4.0F, contentWidth, 1.0F, 0.0F,
                Theme.fade(Theme.BORDER, alpha));

        context.enableScissor(contentX, contentY, contentX + contentWidth, contentY + contentHeight);
        List<Module> modules = LumenClient.modules().inCategory(category);
        int index = 0;
        for (Module module : modules) {
            float rowY = contentY + index * ROW_HEIGHT - (float) scroll;
            if (rowY > contentY - ROW_HEIGHT && rowY < contentY + contentHeight) {
                renderRow(context, module, contentX, Math.round(rowY), contentWidth, mouseX, mouseY, alpha);
            }
            index++;
        }
        context.disableScissor();

        int totalHeight = modules.size() * ROW_HEIGHT;
        if (totalHeight > contentHeight) {
            float trackHeight = contentHeight - 4.0F;
            float thumbHeight = Math.max(12.0F, trackHeight * contentHeight / totalHeight);
            float maxScroll = totalHeight - contentHeight;
            float thumbY = contentY + 2.0F + (trackHeight - thumbHeight) * (float) (scroll / maxScroll);
            Render2D.roundRect(context, contentX + contentWidth + 2.0F, thumbY, 2.0F, thumbHeight, 1.0F,
                    Theme.fade(Theme.ACCENT, alpha * 0.7F));
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderRow(DrawContext context, Module module, int x, int y, int width, int mouseX, int mouseY,
                           float alpha) {
        float rounded = y + 1.0F;
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + ROW_HEIGHT - 2;
        if (hovered) {
            Render2D.roundRect(context, x, rounded, width, ROW_HEIGHT - 2.0F, 5.0F, Theme.fade(Theme.CARD, alpha));
        }
        Render2D.text(context, module.name(), x + 6, y + (ROW_HEIGHT - 10) / 2,
                Theme.fade(module.isEnabled() ? Theme.TEXT : Theme.TEXT_MUTED, alpha));
        Render2D.text(context, module.description(), x + 6 + Render2D.textWidth(module.name()) + 8,
                y + (ROW_HEIGHT - 10) / 2 + 1, Theme.fade(Theme.TEXT_MUTED, alpha * 0.55F));
        renderSwitch(context, x + width - 34, y + 6, module.isEnabled(), alpha);
    }

    private void renderSwitch(DrawContext context, int x, int y, boolean on, float alpha) {
        int track = on ? Theme.mix(Theme.ACCENT, Theme.TEXT_DARK, 0.25F) : Theme.SWITCH_OFF;
        Render2D.roundRect(context, x, y, 24.0F, 12.0F, 6.0F, Theme.fade(track, alpha));
        float knobX = on ? x + 13.0F : x + 2.0F;
        Render2D.roundRect(context, knobX, y + 2.0F, 9.0F, 8.0F, 4.0F, Theme.fade(Theme.TEXT, alpha));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int width = PANEL_WIDTH;
        int height = PANEL_HEIGHT;
        float panelX = (this.width - width) * 0.5F;
        float panelY = (this.height - height) * 0.5F;

        int footerY = Math.round(panelY + height) - PADDING - 18;
        if (isInside(mouseX, mouseY, panelX + 6.0F, footerY, SIDEBAR_WIDTH - 12.0F, 18.0F, panelX, panelY, 1.0F)) {
            MinecraftClient.getInstance().setScreen(new HudEditorScreen());
            return true;
        }

        int tabY = Math.round(panelY) + 42;
        for (Category value : Category.values()) {
            if (isInside(mouseX, mouseY, panelX + 6.0F, tabY - 3.0F, SIDEBAR_WIDTH - 12.0F, 16.0F,
                    panelX, panelY, 1.0F)) {
                category = value;
                scroll = 0.0;
                scrollAnimation.update(0.0F);
                return true;
            }
            tabY += 20;
        }

        int contentY = Math.round(panelY + HEADER_HEIGHT);
        int contentHeight = height - HEADER_HEIGHT - PADDING;
        List<Module> modules = LumenClient.modules().inCategory(category);
        for (int index = 0; index < modules.size(); index++) {
            float rowY = contentY + index * ROW_HEIGHT - (float) scroll;
            if (mouseX >= panelX + SIDEBAR_WIDTH + PADDING && mouseX <= panelX + width - PADDING
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT - 2
                    && mouseY >= contentY && mouseY < contentY + contentHeight) {
                modules.get(index).toggle();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int contentHeight = PANEL_HEIGHT - HEADER_HEIGHT - PADDING;
        int totalHeight = LumenClient.modules().inCategory(category).size() * ROW_HEIGHT;
        int maxScroll = Math.max(0, totalHeight - contentHeight);
        scroll = Math.clamp(scroll - verticalAmount * 12.0, 0.0, maxScroll);
        return true;
    }

    @Override
    public void tick() {
        scrollAnimation.update((float) scroll);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static boolean isInside(double mouseX, double mouseY, float x, float y, float width, float height,
                                    float panelX, float panelY, float scale) {
        float offsetX = panelX + (x - panelX) * scale;
        float offsetY = panelY + (y - panelY) * scale;
        return mouseX >= offsetX && mouseX <= offsetX + width * scale
                && mouseY >= offsetY && mouseY <= offsetY + height * scale;
    }
}
