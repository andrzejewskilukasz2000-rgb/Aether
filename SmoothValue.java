package dev.lumen.client.render;

/** Exponential interpolation towards a target, independent of the frame rate. */
public final class SmoothValue {
    private final float speed;
    private float value;
    private long lastTime = System.nanoTime();

    public SmoothValue(float initial, float speed) {
        this.value = initial;
        this.speed = speed;
    }

    public float update(float target) {
        long now = System.nanoTime();
        float seconds = Math.min((now - lastTime) / 1.0E9F, 0.1F);
        lastTime = now;
        value += (target - value) * (1.0F - (float) Math.exp(-speed * seconds));
        if (Math.abs(target - value) < 0.0005F) {
            value = target;
        }
        return value;
    }

    public float get() {
        return value;
    }
}
