package com.errenx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Locale;

/** Information-only PvP modules. Nothing here aims, clicks or fights for you. */
public final class PvpHud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown, forcedSprint;
    private static int combo;
    private static long lastHit;
    private static double lastReach;

    private PvpHud() {}

    /** Each movable block of the HUD. */
    public enum Module {
        INFO("Info"), KEYS("Keystrokes"), ARMOR("Armor"), POTIONS("Potions"), COUNTER("CPvP counter");

        public final String label;

        Module(String label) {
            this.label = label;
        }
    }

    private static int[] home(Module module, int width, int height) {
        return switch (module) {
            case INFO -> new int[]{2, 2, 130, 130};
            case KEYS -> new int[]{4, 136, 64, 86};
            case ARMOR -> new int[]{width - 52, height - 112, 50, 90};
            case POTIONS -> new int[]{width - 124, 56, 122, 60};
            case COUNTER -> new int[]{width / 2 + 96, height - 32, 116, 30};
        };
    }

    private static int[] saved(Module module) {
        int[] offset = ErrenxClient.config.hud.get(module.name());
        return offset != null && offset.length == 2 ? offset : new int[]{0, 0};
    }

    /** x, y, width, height of a module, kept inside the screen. */
    public static int[] bounds(Module module, int width, int height) {
        int[] b = home(module, width, height);
        int[] o = saved(module);
        b[0] = MathHelper.clamp(b[0] + o[0], 0, Math.max(0, width - b[2]));
        b[1] = MathHelper.clamp(b[1] + o[1], 0, Math.max(0, height - b[3]));
        return b;
    }

    public static void move(Module module, int x, int y, int width, int height) {
        int[] b = home(module, width, height);
        int nx = MathHelper.clamp(x, 0, Math.max(0, width - b[2]));
        int ny = MathHelper.clamp(y, 0, Math.max(0, height - b[3]));
        ErrenxClient.config.hud.put(module.name(), new int[]{nx - b[0], ny - b[1]});
    }

    private static void placed(DrawContext draw, Module module, Runnable content) {
        int width = draw.getScaledWindowWidth(), height = draw.getScaledWindowHeight();
        int[] home = home(module, width, height);
        int[] now = bounds(module, width, height);
        draw.getMatrices().pushMatrix();
        draw.getMatrices().translate((float) (now[0] - home[0]), (float) (now[1] - home[1]));
        content.run();
        draw.getMatrices().popMatrix();
    }

    public static void onHit(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || !(target instanceof LivingEntity)) return;
        Vec3d eye = mc.player.getEyePos();
        Box box = target.getBoundingBox();
        double dx = eye.x - MathHelper.clamp(eye.x, box.minX, box.maxX);
        double dy = eye.y - MathHelper.clamp(eye.y, box.minY, box.maxY);
        double dz = eye.z - MathHelper.clamp(eye.z, box.minZ, box.maxZ);
        lastReach = Math.sqrt(dx * dx + dy * dy + dz * dz);
        lastHit = System.currentTimeMillis();
        combo++;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
        if (ErrenxClient.config.toggleSprint) {
            if (!mc.options.sprintKey.isPressed()) mc.options.sprintKey.setPressed(true);
            forcedSprint = true;
        } else if (forcedSprint) {
            mc.options.sprintKey.setPressed(false);
            forcedSprint = false;
        }
    }

    public static void render(DrawContext draw) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Config c = ErrenxClient.config;
        countClicks(mc);

        placed(draw, Module.INFO, () -> info(draw, mc, c));
        if (c.keystrokes) placed(draw, Module.KEYS, () -> keystrokes(draw, mc, 4, 136));
        if (c.armor) placed(draw, Module.ARMOR, () -> armor(draw, mc));
        if (c.itemCounter) placed(draw, Module.COUNTER, () -> counter(draw, mc));
        if (c.potions) placed(draw, Module.POTIONS, () -> potions(draw, mc));
    }

    private static void info(DrawContext draw, MinecraftClient mc, Config c) {
        int y = 4;
        if (c.watermark) y = line(draw, mc, "Errenx Client", y, 0xFF000000 | c.light());
        if (c.fps) y = line(draw, mc, "FPS " + mc.getCurrentFps(), y, -1);
        if (c.ping && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = line(draw, mc, "Ping " + entry.getLatency() + " ms", y, -1);
        }
        if (c.cps) y = line(draw, mc, "CPS " + LEFT.size() + " | " + RIGHT.size(), y, -1);
        if (c.coords) {
            y = line(draw, mc, "XYZ " + mc.player.getBlockPos().getX() + " " + mc.player.getBlockPos().getY()
                    + " " + mc.player.getBlockPos().getZ() + " " + mc.player.getHorizontalFacing().asString(), y, -1);
        }
        if (c.combo && combo > 0) y = line(draw, mc, "Combo " + combo, y, 0xFFFFD54A);
        if (c.reach && System.currentTimeMillis() - lastHit < 3000) {
            y = line(draw, mc, "Reach " + String.format(Locale.ROOT, "%.2f", lastReach), y, -1);
        }
        if (c.speed) {
            double dx = mc.player.getX() - mc.player.lastX, dz = mc.player.getZ() - mc.player.lastZ;
            y = line(draw, mc, String.format(Locale.ROOT, "Speed %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20), y, -1);
        }
        if (c.clock) y = line(draw, mc, "Time " + LocalTime.now().format(CLOCK), y, -1);
        if (c.toggleSprint) line(draw, mc, "Sprint: toggled", y, 0xFF9A9AA8);
    }

    private static void countClicks(MinecraftClient mc) {
        long window = mc.getWindow().getHandle();
        long now = System.currentTimeMillis();
        boolean l = mc.currentScreen == null
                && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = mc.currentScreen == null
                && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (l && !leftDown) LEFT.add(now);
        if (r && !rightDown) RIGHT.add(now);
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    private static int line(DrawContext draw, MinecraftClient mc, String text, int y, int color) {
        draw.fill(2, y - 2, 8 + mc.textRenderer.getWidth(text), y + 10, 0x80000000);
        draw.drawTextWithShadow(mc.textRenderer, text, 5, y, color);
        return y + 13;
    }

    private static void keystrokes(DrawContext draw, MinecraftClient mc, int x, int y) {
        // Labels follow your own bindings, so ZQSD shows correctly.
        key(draw, mc, mc.options.forwardKey.getBoundKeyLocalizedText().getString(), x + 22, y, 20,
                mc.options.forwardKey.isPressed());
        key(draw, mc, mc.options.leftKey.getBoundKeyLocalizedText().getString(), x, y + 22, 20,
                mc.options.leftKey.isPressed());
        key(draw, mc, mc.options.backKey.getBoundKeyLocalizedText().getString(), x + 22, y + 22, 20,
                mc.options.backKey.isPressed());
        key(draw, mc, mc.options.rightKey.getBoundKeyLocalizedText().getString(), x + 44, y + 22, 20,
                mc.options.rightKey.isPressed());
        key(draw, mc, "LMB", x, y + 44, 31, leftDown);
        key(draw, mc, "RMB", x + 33, y + 44, 31, rightDown);
        key(draw, mc, "___", x, y + 66, 64, mc.options.jumpKey.isPressed());
    }

    private static void key(DrawContext draw, MinecraftClient mc, String label, int x, int y, int w,
                            boolean down) {
        draw.fill(x, y, x + w, y + 20, down ? 0xC0000000 | ErrenxClient.config.light() : 0x80000000);
        draw.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 6, -1);
    }

    private static void armor(DrawContext draw, MinecraftClient mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        int x = draw.getScaledWindowWidth() - 22;
        int y = draw.getScaledWindowHeight() - 110;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            draw.drawItem(stack, x, y);
            if (stack.isDamageable()) {
                int left = stack.getMaxDamage() - stack.getDamage();
                String text = Integer.toString(left);
                int color = left * 5 < stack.getMaxDamage() ? 0xFFFF5555 : -1;
                draw.drawTextWithShadow(mc.textRenderer, text, x - 3 - mc.textRenderer.getWidth(text), y + 4, color);
            }
            y += 18;
        }
    }

    /** How many crystal PvP supplies you carry. */
    private static void counter(DrawContext draw, MinecraftClient mc) {
        Item[] items = {Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.OBSIDIAN,
                Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE, Items.ENDER_PEARL};
        int x = draw.getScaledWindowWidth() / 2 + 98;
        int y = draw.getScaledWindowHeight() - 20;
        PlayerInventory inventory = mc.player.getInventory();
        for (Item item : items) {
            int count = 0;
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack stack = inventory.getStack(i);
                if (stack.isOf(item)) count += stack.getCount();
            }
            if (count == 0) continue;
            draw.drawItem(new ItemStack(item), x, y);
            draw.drawCenteredTextWithShadow(mc.textRenderer, Integer.toString(count), x + 8, y - 9, -1);
            x += 19;
        }
    }

    private static void potions(DrawContext draw, MinecraftClient mc) {
        int y = 56;
        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "--" : String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            String text = effect.getEffectType().value().getName().getString()
                    + (effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "") + "  " + time;
            draw.drawTextWithShadow(mc.textRenderer, text,
                    draw.getScaledWindowWidth() - 4 - mc.textRenderer.getWidth(text), y, -1);
            y += 11;
        }
    }
}
