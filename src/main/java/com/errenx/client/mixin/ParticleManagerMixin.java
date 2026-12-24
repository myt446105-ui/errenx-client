package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides the big explosion clouds so you can see during crystal fights. */
@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void errenx$lessExplosions(ParticleEffect effect, double x, double y, double z,
                                       double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        if (ErrenxClient.config.lessExplosions && (effect.getType() == ParticleTypes.EXPLOSION
                || effect.getType() == ParticleTypes.EXPLOSION_EMITTER)) {
            cir.setReturnValue(null);
        }
    }
}
