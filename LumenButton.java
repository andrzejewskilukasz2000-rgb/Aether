package dev.lumen.client.gui;

import dev.lumen.client.render.Easing;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.SmoothValue;
import dev.lumen.client.render.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

/** Flat, rounded button with a hover animation and no vanilla texture. */
public final class LumenButton extends PressableWidget {
    private final Runnable action;
    private final SmoothValue hoverAnimation = new SmoothValue(0.0F, 14.0F);
    private final SmoothValue pressAnimation = new SmoothValue(0.0F, 22.0F);

    public LumenButton(int x, int y, int width, int height, Text label, Runnable action) {
        super(x, y, width, height, label);
        this.action = action;
    }

    @Override
    public void onPress() {
        if (action != null) {
            action.run();
        }
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        float hover = hoverAnimation.update(isHovered() ? 1.0F : 0.0F);
        float pressed = pressAnimation.update(isFocused() ? 1.0F : 0.0F);
        int background = Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover);
        float width = getWidth() * (1.0F - 0.02F * pressed);

        Render2D.roundRect(context, getX(), getY(), getWidth(), getHeight(), 6.0F, background);
        Render2D.outline(context, getX(), getY(), getWidth(), getHeight(), 6.0F, 1.0F,
                Theme.fade(Theme.ACCENT, 0.15F + 0.55F * hover));
        Render2D.roundRect(context, getX() + 6.0F, getY() + getHeight() * 0.5F - 1.0F * hover,
                2.0F, Math.max(2.0F, getHeight() * 0.55F), 1.0F, Theme.fade(Theme.ACCENT, 0.3F + 0.7F * hover));
        Render2D.centeredText(context, getMessage().getString(), getX() + getWidth() / 2,
                getY() + (getHeight() - 8) / 2, Theme.TEXT);

        if (pressed > 0.01F) {
            Render2D.roundRect(context, getX(), getY(), getWidth(), getHeight(), 6.0F,
                    Theme.fade(Theme.ACCENT, 0.08F * pressed));
        }
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        pressAnimation.update(focused ? 1.0F : 0.0F);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }

    /** Kept for callers that want the eased hover value. */
    public float hoverStrength() {
        return Easing.outCubic(hoverAnimation.get());
    }
}
