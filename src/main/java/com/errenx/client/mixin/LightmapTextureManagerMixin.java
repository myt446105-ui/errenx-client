package com.errenx.client.mixin;

import com.errenx.client.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void errenx$begin(float delta, CallbackInfo ci) {
        Fullbright.computingLightmap = true;
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void errenx$end(float delta, CallbackInfo ci) {
        Fullbright.computingLightmap = false;
    }
}
