package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Slowly changing rainbow clouds. */
@Mixin(CloudRenderer.class)
public class CloudRendererMixin {
    @ModifyVariable(method = "renderClouds", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int errenx$rainbowClouds(int color) {
        if (!ErrenxClient.config.cloudSky) return color;
        float hue = (System.currentTimeMillis() % 20000L) / 20000f;
        return (color & 0xFF000000) | (MathHelper.hsvToRgb(hue, 0.45f, 1f) & 0xFFFFFF);
    }
}
