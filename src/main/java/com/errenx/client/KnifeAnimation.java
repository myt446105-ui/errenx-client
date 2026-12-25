package com.errenx.client;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** First person knife moves: a spin when you draw it, a flip when you swing, a sway while idle. */
public final class KnifeAnimation {
    private static final long DRAW = 650;
    private static Item last;
    private static long drawnAt;

    private KnifeAnimation() {}

    public static void apply(AbstractClientPlayerEntity player, ItemStack item, float swing, MatrixStack matrices) {
        long now = System.currentTimeMillis();
        if (item.getItem() != last) {
            last = item.getItem();
            drawnAt = now;
        }
        if (!item.isIn(ItemTags.SWORDS)) return;

        float side = player.getMainArm() == Arm.RIGHT ? 1f : -1f;
        float t = Math.min(1f, (now - drawnAt) / (float) DRAW);
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        float draw = 360f * (1f - ease);
        float flip = swing > 0 ? MathHelper.sin(swing * MathHelper.PI) : 0f;
        float sway = MathHelper.sin((now % 3000L) / 3000f * MathHelper.TAU);

        // turn around the spot where the item sits, not around the camera
        matrices.translate(side * 0.56f, -0.52f + sway * 0.012f, -0.72f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (draw + flip * 35f + sway * 3f)));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * flip * -30f));
        matrices.translate(side * -0.56f, 0.52f, 0.72f);
    }
}
