package dev.lumen.client.hud;

/** Rolling average of the vanilla FPS counter, updated once per client tick. */
public final class FpsTracker {
    private static final int SAMPLES = 20;

    private static final int[] BUFFER = new int[SAMPLES];
    private static int index;
    private static int count;
    private static int lastFps;

    private FpsTracker() {
    }

    public static void onTick(int fps) {
        lastFps = fps;
        BUFFER[index] = fps;
        index = (index + 1) % SAMPLES;
        if (count < SAMPLES) {
            count++;
        }
    }

    public static int raw() {
        return lastFps;
    }

    public static int average() {
        if (count == 0) {
            return lastFps;
        }
        int sum = 0;
        for (int i = 0; i < count; i++) {
            sum += BUFFER[i];
        }
        return sum / count;
    }

    public static int peak() {
        int peak = 0;
        for (int i = 0; i < count; i++) {
            peak = Math.max(peak, BUFFER[i]);
        }
        return peak;
    }
}
