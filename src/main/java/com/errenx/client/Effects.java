package com.errenx.client;

import com.errenx.client.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.Locale;

/** Purely decorative effects. They only add things to your own screen. */
public final class Effects {
    private static final Random RANDOM = Random.create();

    private Effects() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.isPaused()) return;
        Config c = ErrenxClient.config;
        screenEffect(mc, c);

        if (c.swordSlash && mc.player.handSwinging && mc.player.handSwingTicks == 1
                && mc.player.getMainHandStack().isIn(ItemTags.SWORDS)) {
            slash(mc);
        }

        if (c.mist) {
            double x = mc.player.getX() + (RANDOM.nextDouble() - 0.5) * 24;
            double z = mc.player.getZ() + (RANDOM.nextDouble() - 0.5) * 24;
            mc.world.addParticleClient(ParticleTypes.CLOUD, x, mc.player.getY() + 0.1, z, 0.005, 0.0, 0.005);
        }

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

    /** Keeps the chosen shader on. The game drops it when you change perspective, so check every tick. */
    private static void screenEffect(MinecraftClient mc, Config c) {
        GameRendererAccessor renderer = (GameRendererAccessor) mc.gameRenderer;
        Identifier current = renderer.errenx$getPostProcessorId();
        int index = Math.floorMod(c.screenEffect, Config.SCREEN_EFFECTS.length);
        if (index != 0) {
            Identifier wanted = Identifier.of("errenx", Config.SCREEN_EFFECTS[index].toLowerCase(Locale.ROOT));
            if (!wanted.equals(current)) renderer.errenx$setPostProcessor(wanted);
        } else if (current != null && current.getNamespace().equals("errenx")) {
            mc.gameRenderer.clearPostProcessor();
        }
    }

    /** A short arc of theme-colored dust in front of you. */
    private static void slash(MinecraftClient mc) {
        DustParticleEffect dust = new DustParticleEffect(ErrenxClient.config.light(), 0.6f);
        float yaw = mc.player.getYaw();
        Vec3d eye = mc.player.getEyePos();
        for (int i = 0; i <= 18; i++) {
            double angle = Math.toRadians(yaw - 55 + i * 110 / 18.0);
            double y = eye.y - 0.25 - i * 0.025;
            mc.world.addParticleClient(dust, eye.x - Math.sin(angle) * 1.9, y, eye.z + Math.cos(angle) * 1.9,
                    0.0, 0.0, 0.0);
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
