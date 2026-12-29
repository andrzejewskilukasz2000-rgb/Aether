package dev.lumen.client.render;

public final class Easing {
    private Easing() {
    }

    public static float outCubic(float t) {
        float inverse = 1.0F - Math.clamp(t, 0.0F, 1.0F);
        return 1.0F - inverse * inverse * inverse;
    }

    public static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }
}
