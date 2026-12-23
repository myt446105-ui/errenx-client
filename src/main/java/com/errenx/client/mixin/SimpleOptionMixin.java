package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import com.errenx.client.Fullbright;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleOption.class)
public class SimpleOptionMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void errenx$fullbright(CallbackInfoReturnable<Object> cir) {
        if (Fullbright.computingLightmap && ErrenxClient.config.fullbright
                && (Object) this == MinecraftClient.getInstance().options.getGamma()) {
            cir.setReturnValue(15.0);
        }
    }
}
