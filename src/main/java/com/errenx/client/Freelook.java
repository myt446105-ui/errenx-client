package com.errenx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;

/** Hold the key to look around your player without turning. */
public final class Freelook {
    public static KeyBinding key;
    public static boolean active;
    public static float yaw, pitch;
    private static Perspective previous;

    private Freelook() {}

    public static void tick(MinecraftClient mc) {
        boolean wanted = ErrenxClient.config.freelook && key.isPressed()
                && mc.player != null && mc.currentScreen == null;
        if (wanted && !active) {
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            previous = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            active = true;
        } else if (!wanted && active) {
            mc.options.setPerspective(previous);
            active = false;
        }
    }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }
}
