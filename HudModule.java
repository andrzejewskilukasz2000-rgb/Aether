package dev.lumen.client.hud;

import com.google.gson.JsonObject;
import dev.lumen.client.module.Category;
import dev.lumen.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** A module that draws itself on the HUD and can be dragged in the HUD editor. */
public abstract class HudModule extends Module {
    protected static final float PADDING = 3.0F;
    protected static final float SPACING = 4.0F;

    private static int spawnIndex;

    private final int spawnSlot;
    private float x = -1.0F;
    private float y = -1.0F;

    protected HudModule(String id, String name, String description, boolean enabledByDefault) {
        super(id, name, description, Category.HUD, enabledByDefault);
        this.spawnSlot = spawnIndex++;
    }

    public final float x() {
        return x;
    }

    public final float y() {
        return y;
    }

    public final void setPosition(float x, float y) {
        MinecraftClient client = MinecraftClient.getInstance();
        float limitX = Math.max(0.0F, client.getWindow().getScaledWidth() - width());
        float limitY = Math.max(0.0F, client.getWindow().getScaledHeight() - height());
        this.x = Math.clamp(x, 0.0F, limitX);
        this.y = Math.clamp(y, 0.0F, limitY);
    }

    /** Draws the module and returns its bounding box as {x, y, width, height}. */
    public abstract float[] render(DrawContext context, int screenWidth, int screenHeight);

    public final boolean isHovered(double mouseX, double mouseY) {
        return isEnabled() && mouseX >= x && mouseX <= x + width() && mouseY >= y && mouseY <= y + height();
    }

    public final float width() {
        return lastWidth;
    }

    public final float height() {
        return lastHeight;
    }

    /** Applies the spawn position the first time the module is rendered. */
    protected final void placeIfNeeded(float fallbackX, float fallbackY) {
        if (x < 0.0F && y < 0.0F) {
            x = fallbackX;
            y = fallbackY;
        }
    }

    protected final void measure(float width, float height) {
        this.lastWidth = width;
        this.lastHeight = height;
    }

    protected final float defaultX() {
        return 4.0F;
    }

    protected final float defaultY() {
        return 4.0F + spawnSlot * 26.0F;
    }

    private float lastWidth = 40.0F;
    private float lastHeight = 14.0F;

    @Override
    public void read(JsonObject json) {
        super.read(json);
        if (json.has("x") && json.has("y")) {
            setPosition(json.get("x").getAsFloat(), json.get("y").getAsFloat());
        }
    }

    @Override
    public void write(JsonObject json) {
        super.write(json);
        json.addProperty("x", x);
        json.addProperty("y", y);
    }
}
