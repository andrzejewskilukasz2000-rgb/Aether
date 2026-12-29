package dev.lumen.client.render;

import dev.lumen.client.mixin.DrawContextAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

/**
 * Small 2D renderer on top of DrawContext. Shapes go into the vanilla GUI layer, so neighbouring
 * shapes share a single draw call. Vertices are emitted counter-clockwise because that layer culls.
 */
public final class Render2D {
    private static final int CORNER_SEGMENTS = 6;
    private static final int POINTS = 4 * (CORNER_SEGMENTS + 1);
    private static final float[] COS = new float[POINTS];
    private static final float[] SIN = new float[POINTS];

    static {
        // Corner order: top-left, bottom-left, bottom-right, top-right.
        for (int corner = 0; corner < 4; corner++) {
            for (int i = 0; i <= CORNER_SEGMENTS; i++) {
                double degrees = 270.0 - corner * 90.0 - 90.0 * i / CORNER_SEGMENTS;
                int index = corner * (CORNER_SEGMENTS + 1) + i;
                COS[index] = (float) Math.cos(Math.toRadians(degrees));
                SIN[index] = (float) Math.sin(Math.toRadians(degrees));
            }
        }
    }

    private Render2D() {
    }

    /** Filled rounded rectangle with a one-pixel anti-aliased edge. */
    public static void roundRect(DrawContext context, float x, float y, float width, float height,
                                 float radius, int color) {
        if (color >>> 24 == 0 || width <= 0.0F || height <= 0.0F) {
            return;
        }
        float feather = pixelSize() * 0.5F;
        float r = clampRadius(radius, width, height, feather);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        VertexConsumer buffer = buffer(context);
        float centerX = x + width * 0.5F;
        float centerY = y + height * 0.5F;

        for (int i = 0; i < POINTS; i++) {
            int next = (i + 1) % POINTS;
            float x1 = pointX(i, x, width, r, -feather);
            float y1 = pointY(i, y, height, r, -feather);
            float x2 = pointX(next, x, width, r, -feather);
            float y2 = pointY(next, y, height, r, -feather);
            vertex(buffer, matrix, centerX, centerY, color);
            vertex(buffer, matrix, x1, y1, color);
            vertex(buffer, matrix, x2, y2, color);
            vertex(buffer, matrix, x2, y2, color);
        }

        int clear = color & 0x00FFFFFF;
        ring(buffer, matrix, x, y, width, height, r, -feather, feather, color, clear);
    }

    /** Anti-aliased outline drawn just inside the rectangle. */
    public static void outline(DrawContext context, float x, float y, float width, float height,
                               float radius, float thickness, int color) {
        if (color >>> 24 == 0 || width <= 0.0F || height <= 0.0F) {
            return;
        }
        float feather = pixelSize() * 0.5F;
        float r = clampRadius(radius, width, height, feather);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        VertexConsumer buffer = buffer(context);
        float inner = -Math.max(thickness, feather * 2.0F);
        int clear = color & 0x00FFFFFF;
        ring(buffer, matrix, x, y, width, height, r, -feather, feather, color, clear);
        ring(buffer, matrix, x, y, width, height, r, inner, -feather, color, color);
        ring(buffer, matrix, x, y, width, height, r, inner - feather, inner, clear, color);
    }

    /** Soft radial light that fades to transparent at its edge. */
    public static void glow(DrawContext context, float centerX, float centerY, float radius, int color) {
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        VertexConsumer buffer = buffer(context);
        int clear = color & 0x00FFFFFF;
        int segments = 48;
        for (int i = 0; i < segments; i++) {
            double from = -2.0 * Math.PI * i / segments;
            double to = -2.0 * Math.PI * (i + 1) / segments;
            float x2 = centerX + (float) Math.cos(to) * radius;
            float y2 = centerY + (float) Math.sin(to) * radius;
            vertex(buffer, matrix, centerX, centerY, color);
            vertex(buffer, matrix, centerX + (float) Math.cos(from) * radius,
                    centerY + (float) Math.sin(from) * radius, clear);
            vertex(buffer, matrix, x2, y2, clear);
            vertex(buffer, matrix, x2, y2, clear);
        }
    }

    public static void text(DrawContext context, String text, int x, int y, int color) {
        // The vanilla font treats alpha values below 4 as fully opaque.
        if (color >>> 24 >= 4) {
            context.drawText(font(), text, x, y, color, false);
        }
    }

    public static void centeredText(DrawContext context, String text, int centerX, int y, int color) {
        text(context, text, centerX - font().getWidth(text) / 2, y, color);
    }

    public static int textWidth(String text) {
        return font().getWidth(text);
    }

    private static TextRenderer font() {
        return MinecraftClient.getInstance().textRenderer;
    }

    private static VertexConsumer buffer(DrawContext context) {
        return ((DrawContextAccessor) context).lumen$getVertexConsumers().getBuffer(RenderLayer.getGui());
    }

    private static float pixelSize() {
        return (float) (1.0 / MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    private static float clampRadius(float radius, float width, float height, float feather) {
        return Math.max(feather, Math.min(radius, Math.min(width, height) * 0.5F));
    }

    private static void ring(VertexConsumer buffer, Matrix4f matrix, float x, float y, float width, float height,
                             float radius, float innerOffset, float outerOffset, int innerColor, int outerColor) {
        for (int i = 0; i < POINTS; i++) {
            int next = (i + 1) % POINTS;
            vertex(buffer, matrix, pointX(i, x, width, radius, innerOffset),
                    pointY(i, y, height, radius, innerOffset), innerColor);
            vertex(buffer, matrix, pointX(i, x, width, radius, outerOffset),
                    pointY(i, y, height, radius, outerOffset), outerColor);
            vertex(buffer, matrix, pointX(next, x, width, radius, outerOffset),
                    pointY(next, y, height, radius, outerOffset), outerColor);
            vertex(buffer, matrix, pointX(next, x, width, radius, innerOffset),
                    pointY(next, y, height, radius, innerOffset), innerColor);
        }
    }

    private static float pointX(int index, float x, float width, float radius, float offset) {
        boolean left = index / (CORNER_SEGMENTS + 1) < 2;
        float center = left ? x + radius : x + width - radius;
        return center + COS[index] * Math.max(0.0F, radius + offset);
    }

    private static float pointY(int index, float y, float height, float radius, float offset) {
        int corner = index / (CORNER_SEGMENTS + 1);
        boolean top = corner == 0 || corner == 3;
        float center = top ? y + radius : y + height - radius;
        return center + SIN[index] * Math.max(0.0F, radius + offset);
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, int color) {
        buffer.vertex(matrix, x, y, 0.0F).color(color);
    }
}
