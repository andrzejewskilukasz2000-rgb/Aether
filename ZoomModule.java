package dev.lumen.client.module.modules;

import com.google.gson.JsonObject;
import dev.lumen.client.LumenClient;
import dev.lumen.client.module.Category;
import dev.lumen.client.module.Module;
import dev.lumen.client.render.SmoothValue;

public final class ZoomModule extends Module {
    private static final double CAMERA_RESPONSE = 18.0;

    private final SmoothValue progress = new SmoothValue(0.0F, 12.0F);
    private final AxisSmoother horizontal = new AxisSmoother();
    private final AxisSmoother vertical = new AxisSmoother();
    private double factor = 4.0;

    public ZoomModule() {
        super("zoom", "Zoom", "Hold C to zoom in", Category.GAMEPLAY, true);
    }

    /** Called while the world FOV is computed. */
    public float applyFov(float fov) {
        float value = progress.update(isActive() ? 1.0F : 0.0F);
        return value < 0.001F ? fov : (float) (fov / currentFactor());
    }

    public double smoothHorizontal(double delta) {
        return horizontal.apply(delta);
    }

    public double smoothVertical(double delta) {
        return vertical.apply(delta);
    }

    private boolean isActive() {
        return isEnabled() && LumenClient.isZoomKeyDown();
    }

    /** Interpolating the exponent keeps the perceived zoom speed constant. */
    private double currentFactor() {
        return Math.pow(factor, progress.get());
    }

    @Override
    public void read(JsonObject json) {
        super.read(json);
        if (json.has("factor")) {
            factor = Math.clamp(json.get("factor").getAsDouble(), 1.5, 20.0);
        }
    }

    @Override
    public void write(JsonObject json) {
        super.write(json);
        json.addProperty("factor", factor);
    }

    /** Spreads mouse movement over several frames and lowers sensitivity to match the zoom. */
    private final class AxisSmoother {
        private double pending;
        private long lastTime = System.nanoTime();

        private double apply(double delta) {
            long now = System.nanoTime();
            double seconds = Math.min((now - lastTime) / 1.0E9, 0.1);
            lastTime = now;
            if (progress.get() < 0.001F) {
                pending = 0.0;
                return delta;
            }
            pending += delta / currentFactor();
            double step = pending * (1.0 - Math.exp(-CAMERA_RESPONSE * seconds));
            pending -= step;
            return step;
        }
    }
}
