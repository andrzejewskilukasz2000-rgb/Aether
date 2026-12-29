package dev.lumen.client.render;

/** Colour palette (ARGB). */
public final class Theme {
    public static final int ACCENT = 0xFF38BDF8;
    public static final int BACKGROUND_TOP = 0xFF0B1120;
    public static final int BACKGROUND_BOTTOM = 0xFF05070D;
    public static final int PANEL = 0xD90B0F19;
    public static final int SIDEBAR = 0x66000000;
    public static final int CARD = 0x14FFFFFF;
    public static final int CARD_HOVER = 0x26FFFFFF;
    public static final int BORDER = 0x1FFFFFFF;
    public static final int SWITCH_OFF = 0xFF334155;
    public static final int HUD_BACKGROUND = 0x8C0B0F19;
    public static final int TEXT = 0xFFF1F5F9;
    public static final int TEXT_MUTED = 0xFF94A3B8;
    public static final int TEXT_DARK = 0xFF0B1120;

    private Theme() {
    }

    public static int fade(int color, float alpha) {
        int a = Math.round((color >>> 24) * Math.clamp(alpha, 0.0F, 1.0F));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    public static int mix(int from, int to, float t) {
        float amount = Math.clamp(t, 0.0F, 1.0F);
        int a = channel(from >>> 24, to >>> 24, amount);
        int r = channel(from >> 16 & 0xFF, to >> 16 & 0xFF, amount);
        int g = channel(from >> 8 & 0xFF, to >> 8 & 0xFF, amount);
        int b = channel(from & 0xFF, to & 0xFF, amount);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int channel(int from, int to, float t) {
        return Math.round(from + (to - from) * t);
    }
}
