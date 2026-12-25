package dev.kyotoao;

import dev.kyotoao.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Cosmetics. Drawn with particles that only this client sees. */
public final class Effects {
    private static boolean wasOnGround = true;
    private static double lastX, lastZ;
    private static int age;

    private static ParticleEffect dust() {
        return new DustParticleEffect(Theme.accent() & 0xFFFFFF, 0.8f);
    }

    static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        age++;
        double moved = Math.hypot(p.getX() - lastX, p.getZ() - lastZ);
        lastX = p.getX();
        lastZ = p.getZ();
        if (moved < 10) Stats.now.distance += moved;

        boolean jumped = wasOnGround && !p.isOnGround() && p.getVelocity().y > 0;
        wasOnGround = p.isOnGround();
        if (jumped) Stats.now.jumps++;

        // Keep the view clear in first person.
        boolean thirdPerson = !client.options.getPerspective().isFirstPerson();

        if (jumped && Modules.on("jump")) ring(client, p.getX(), p.getY() + 0.05, p.getZ(), 0.8, 24);
        if (Modules.on("trail") && moved > 0.05) add(client, dust(), p.getX(), p.getY() + 0.15, p.getZ());
        if (thirdPerson && Modules.on("halo") && age % 2 == 0) {
            ring(client, p.getX(), p.getY() + p.getHeight() + 0.3, p.getZ(), 0.35, 10);
        }
        if (thirdPerson && Modules.on("aura") && age % 3 == 0) {
            double a = age * 0.25;
            add(client, ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 0.7,
                    p.getY() + 0.4 + (age % 30) / 25.0, p.getZ() + Math.sin(a) * 0.7);
        }
    }

    static void ripple(MinecraftClient client, Entity target) {
        ring(client, target.getX(), target.getY() + target.getHeight() / 2, target.getZ(), 0.7, 20);
    }

    private static void ring(MinecraftClient client, double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            add(client, dust(), x + Math.cos(a) * radius, y, z + Math.sin(a) * radius);
        }
    }

    private static void add(MinecraftClient client, ParticleEffect effect, double x, double y, double z) {
        if (client.world != null) client.world.addParticleClient(effect, x, y, z, 0, 0, 0);
    }
}
