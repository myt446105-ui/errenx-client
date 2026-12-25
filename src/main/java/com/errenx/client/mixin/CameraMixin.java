package com.errenx.client.mixin;

import com.errenx.client.Freelook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    // Right after the camera copies the player's rotation, swap in the freelook one.
    @Inject(method = "update", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V",
                    ordinal = 0, shift = At.Shift.AFTER))
    private void errenx$freelook(CallbackInfo ci) {
        if (Freelook.active) setRotation(Freelook.yaw, Freelook.pitch);
    }
}
