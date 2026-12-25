package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Shows a permanent sunset on your screen. The real world time is not changed. */
@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @ModifyVariable(method = "setTime", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private long errenx$sunsetTime(long timeOfDay) {
        return ErrenxClient.config.sunsetSky ? 12500L : timeOfDay;
    }

    @ModifyVariable(method = "setTime", at = @At("HEAD"), argsOnly = true, require = 0)
    private boolean errenx$holdSunset(boolean shouldTick) {
        return !ErrenxClient.config.sunsetSky && shouldTick;
    }
}
