package com.errenx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;

/** Purely decorative effects. They only add things to your own screen. */
public final class Effects {
    private static final Random RANDOM = Random.create();

    private Effects() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.isPaused()) return;
        Config c = ErrenxClient.config;

        if (c.ambience) {
            // a few glowing motes drifting around you
            for (int i = 0; i < 2; i++) {
                double x = mc.player.getX() + (RANDOM.nextDouble() - 0.5) * 22;
                double y = mc.player.getY() + RANDOM.nextDouble() * 7;
                double z = mc.player.getZ() + (RANDOM.nextDouble() - 0.5) * 22;
                mc.world.addParticleClient(ParticleTypes.END_ROD, x, y, z,
                        (RANDOM.nextDouble() - 0.5) * 0.01, 0.004, (RANDOM.nextDouble() - 0.5) * 0.01);
            }
        }

        if (c.afterglow) {
            for (Entity entity : mc.world.getEntities()) {
                if (!(entity instanceof LivingEntity living) || living.deathTime != 1
                        || entity.squaredDistanceTo(mc.player) > 32 * 32) continue;
                for (int i = 0; i < 40; i++) {
                    mc.world.addParticleClient(ParticleTypes.END_ROD,
                            entity.getParticleX(0.7), entity.getRandomBodyY(), entity.getParticleZ(0.7),
                            0.0, 0.03 + RANDOM.nextDouble() * 0.07, 0.0);
                }
            }
        }
    }

    public static void hitSplash(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || !ErrenxClient.config.hitSplash) return;
        DustParticleEffect dust = new DustParticleEffect(ErrenxClient.config.light(), 1.4f);
        for (int i = 0; i < 24; i++) {
            mc.world.addParticleClient(dust,
                    target.getParticleX(0.9), target.getRandomBodyY(), target.getParticleZ(0.9), 0.0, 0.0, 0.0);
        }
    }

    /** A soft tint of your theme color at the top and bottom of the screen. */
    public static void haze(DrawContext draw) {
        if (!ErrenxClient.config.haze) return;
        int w = draw.getScaledWindowWidth(), h = draw.getScaledWindowHeight();
        int light = ErrenxClient.config.light(), dark = ErrenxClient.config.dark();
        draw.fillGradient(0, 0, w, h / 3, 0x30000000 | light, light);
        draw.fillGradient(0, h * 2 / 3, w, h, dark, 0x38000000 | dark);
    }
}
