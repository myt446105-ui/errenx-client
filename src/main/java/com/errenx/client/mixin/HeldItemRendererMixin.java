package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import com.errenx.client.KnifeAnimation;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Holds your items lower and further away so they block less of the screen. */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void errenx$lower(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                              float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                              OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        if (ErrenxClient.config.lowHands) matrices.translate(0.0f, -0.14f, -0.16f);
        if (ErrenxClient.config.knifeAnimation && hand == Hand.MAIN_HAND) {
            KnifeAnimation.apply(player, item, swingProgress, matrices);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void errenx$restore(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
