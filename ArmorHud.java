package dev.lumen.client.hud.modules;

import dev.lumen.client.hud.HudModule;
import dev.lumen.client.render.Render2D;
import dev.lumen.client.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;

/** Armour slots plus held items, drawn as item icons with durability bars. */
public final class ArmorHud extends HudModule {
    private static final int SLOT = 18;

    public ArmorHud() {
        super("armor", "Armor Status", "Armour and held item durability", true);
    }

    @Override
    public float[] render(DrawContext context, int screenWidth, int screenHeight) {
        placeIfNeeded(screenWidth - 108.0F, 4.0F);

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            measure(SLOT * 6.0F + PADDING * 2.0F, SLOT + PADDING * 2.0F);
            return new float[]{x(), y(), width(), height()};
        }

        ItemStack[] armor = new ItemStack[6];
        for (int i = 0; i < 4; i++) {
            armor[i] = player.getInventory().getArmorStack(3 - i);
        }
        armor[4] = player.getMainHandStack();
        armor[5] = player.getOffHandStack();

        int shown = 0;
        for (ItemStack stack : armor) {
            if (!stack.isEmpty()) {
                shown++;
            }
        }
        float width = PADDING * 2.0F + Math.max(1, shown) * SLOT;
        float height = SLOT + PADDING * 2.0F;
        measure(width, height);

        float slotX = x() + PADDING;
        for (ItemStack stack : armor) {
            if (stack.isEmpty()) {
                continue;
            }
            int itemX = Math.round(slotX);
            int itemY = Math.round(y() + PADDING + 1.0F);
            context.drawItem(stack, itemX, itemY);
            if (stack.isDamageable() && stack.getDamage() > 0) {
                float ratio = 1.0F - stack.getDamage() / (float) stack.getMaxDamage();
                Render2D.roundRect(context, itemX + 2.0F, itemY + 15.0F, 14.0F, 2.0F, 1.0F,
                        Theme.fade(Theme.TEXT_MUTED, 0.4F));
                Render2D.roundRect(context, itemX + 2.0F, itemY + 15.0F, 14.0F * ratio, 2.0F, 1.0F,
                        durabilityColor(ratio));
            }
            slotX += SLOT;
        }
        return new float[]{x(), y(), width, height};
    }

    private static int durabilityColor(float ratio) {
        if (ratio > 0.6F) {
            return 0xFF4ADE80;
        }
        if (ratio > 0.25F) {
            return 0xFFFACC15;
        }
        return 0xFFF87171;
    }
}
