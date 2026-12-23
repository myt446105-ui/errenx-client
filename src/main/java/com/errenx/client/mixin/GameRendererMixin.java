package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void errenx$zoom(Camera camera, float tickDelta, boolean changingFov,
                             CallbackInfoReturnable<Float> cir) {
        if (changingFov && ErrenxClient.zoomKey != null && ErrenxClient.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValueF() / 4.0f);
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void errenx$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (ErrenxClient.config.noHurtCam) ci.cancel();
    }
}
