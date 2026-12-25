package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Glass: draws your own body see-through on your screen. */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    private static boolean errenx$glass(LivingEntityRenderState state) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return ErrenxClient.config.glass && mc.player != null && !state.invisible
                && state instanceof PlayerEntityRenderState player && player.id == mc.player.getId();
    }

    // second boolean of getRenderLayer is "translucent"
    @ModifyVariable(method = "getRenderLayer", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private boolean errenx$translucent(boolean translucent, LivingEntityRenderState state) {
        return translucent || errenx$glass(state);
    }

    // first boolean is "showBody"; it has to be off for the translucent layer to be picked
    @ModifyVariable(method = "getRenderLayer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean errenx$notSolid(boolean showBody, LivingEntityRenderState state) {
        return showBody && !errenx$glass(state);
    }

    @Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
    private void errenx$alpha(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (errenx$glass(state)) cir.setReturnValue(0x80000000 | (cir.getReturnValueI() & 0xFFFFFF));
    }
}
