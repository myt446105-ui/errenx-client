package dev.kyotoao;

import dev.kyotoao.ui.HudEditorScreen;
import dev.kyotoao.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
    private static final int[] fpsGraph = new int[40];
    private static boolean leftDown, rightDown;
    private static final long start = System.currentTimeMillis();
    private static double speed, lastX, lastZ;
    private static int ticks;

    static void tick(MinecraftClient client) {
        speed = Math.hypot(client.player.getX() - lastX, client.player.getZ() - lastZ) * 20;
        lastX = client.player.getX();
        lastZ = client.player.getZ();
        if (++ticks % 5 == 0) {
            System.arraycopy(fpsGraph, 1, fpsGraph, 0, fpsGraph.length - 1);
            fpsGraph[fpsGraph.length - 1] = client.getCurrentFps();
        }
    }

    static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        countClicks(client);
        if (client.player == null || client.options.hudHidden || client.currentScreen instanceof HudEditorScreen) return;
        for (Module m : Modules.all()) {
            if (m.tab == Module.Tab.HUD && m.enabled) draw(ctx, client, m, false);
        }
    }

    private static void countClicks(MinecraftClient client) {
        long handle = client.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (client.currentScreen == null) {
            if (l && !leftDown) leftClicks.add(now);
            if (r && !rightDown) rightClicks.add(now);
        }
        leftDown = l;
        rightDown = r;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();
    }

    /** Draws one element and records its size so the editor can drag it. */
    public static void draw(DrawContext ctx, MinecraftClient client, Module m, boolean editing) {
        switch (m.id) {
            case "keys" -> keys(ctx, client, m);
            case "armor" -> armor(ctx, client, m, editing);
            case "fps" -> {
                panel(ctx, client, m, List.of("FPS " + client.getCurrentFps()), 16);
                int max = 1;
                for (int v : fpsGraph) max = Math.max(max, v);
                for (int i = 0; i < fpsGraph.length; i++) {
                    int h = fpsGraph[i] * 12 / max;
                    ctx.fill(m.x + 5 + i, m.y + m.height - 4 - h, m.x + 6 + i, m.y + m.height - 4, Theme.accent());
                }
            }
            default -> {
                List<String> lines = lines(client, m);
                if (lines.isEmpty() && editing) lines = List.of(m.name);
                if (lines.isEmpty()) { m.width = 0; m.height = 0; return; }
                panel(ctx, client, m, lines, 0);
            }
        }
    }

    private static List<String> lines(MinecraftClient client, Module m) {
        var p = client.player;
        List<String> out = new ArrayList<>();
        switch (m.id) {
            case "clock" -> out.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            case "coords" -> out.add(String.format("XYZ %d %d %d", p.getBlockX(), p.getBlockY(), p.getBlockZ()));
            case "cps" -> out.add("CPS " + leftClicks.size() + " | " + rightClicks.size());
            case "direction" -> {
                String[] names = {"South", "South West", "West", "North West", "North", "North East", "East", "South East"};
                out.add(names[Math.floorMod(Math.round(p.getYaw() / 45f), 8)]);
            }
            case "memory" -> {
                Runtime rt = Runtime.getRuntime();
                out.add("RAM " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " / " + rt.maxMemory() / 1048576 + " MB");
            }
            case "ping" -> {
                PlayerListEntry e = client.getNetworkHandler() == null ? null
                        : client.getNetworkHandler().getPlayerListEntry(p.getUuid());
                out.add("Ping " + (e == null ? 0 : e.getLatency()) + " ms");
            }
            case "server" -> {
                ServerInfo info = client.getCurrentServerEntry();
                out.add(info == null ? "Singleplayer" : info.address);
            }
            case "session" -> {
                long s = (System.currentTimeMillis() - start) / 1000;
                out.add(String.format("Session %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
            }
            case "speed" -> out.add(String.format("%.1f blocks/s", speed));
            case "watermark" -> out.add("KyotoAO");
            case "modules" -> {
                for (Module other : Modules.all()) {
                    if (other.enabled && other.tab != Module.Tab.CLIENT && other != m) out.add(other.name);
                }
            }
            case "potions" -> {
                for (StatusEffectInstance e : p.getStatusEffects()) {
                    int s = e.getDuration() / 20;
                    String time = e.isInfinite() ? "∞" : String.format("%d:%02d", s / 60, s % 60);
                    out.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
                }
            }
            case "target" -> {
                if (client.targetedEntity instanceof LivingEntity t) {
                    out.add(t.getName().getString());
                    out.add(String.format("Health %.1f / %.1f", t.getHealth(), t.getMaxHealth()));
                }
            }
            default -> { }
        }
        return out;
    }

    private static void panel(DrawContext ctx, MinecraftClient client, Module m, List<String> lines, int extra) {
        int w = 50;
        for (String s : lines) w = Math.max(w, client.textRenderer.getWidth(s) + 10);
        m.width = w;
        m.height = lines.size() * 11 + 7 + extra;
        Theme.rounded(ctx, m.x, m.y, m.width, m.height, Theme.hudBackground());
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(client.textRenderer, lines.get(i), m.x + 5, m.y + 5 + i * 11, Theme.TEXT);
        }
    }

    private static void keys(DrawContext ctx, MinecraftClient client, Module m) {
        GameOptions o = client.options;
        key(ctx, client, "W", o.forwardKey.isPressed(), m.x + 20, m.y, 18);
        key(ctx, client, "A", o.leftKey.isPressed(), m.x, m.y + 20, 18);
        key(ctx, client, "S", o.backKey.isPressed(), m.x + 20, m.y + 20, 18);
        key(ctx, client, "D", o.rightKey.isPressed(), m.x + 40, m.y + 20, 18);
        key(ctx, client, "LMB", o.attackKey.isPressed(), m.x, m.y + 40, 28);
        key(ctx, client, "RMB", o.useKey.isPressed(), m.x + 30, m.y + 40, 28);
        m.width = 58;
        m.height = 58;
    }

    private static void key(DrawContext ctx, MinecraftClient client, String label, boolean down, int x, int y, int w) {
        Theme.rounded(ctx, x, y, w, 18, down ? Theme.accent() : Theme.hudBackground());
        ctx.drawCenteredTextWithShadow(client.textRenderer, label, x + w / 2, y + 5, Theme.TEXT);
    }

    private static void armor(DrawContext ctx, MinecraftClient client, Module m, boolean editing) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int row = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            int y = m.y + row++ * 18;
            ctx.drawItem(stack, m.x, y);
            if (stack.getMaxDamage() > 0) {
                int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                ctx.drawTextWithShadow(client.textRenderer, percent + "%", m.x + 20, y + 4, Theme.TEXT);
            }
        }
        if (row == 0 && editing) { panel(ctx, client, m, List.of(m.name), 0); return; }
        m.width = 48;
        m.height = row * 18;
    }

    static void crosshair(DrawContext ctx) {
        Module m = Modules.get("crosshair");
        int size = (int) m.get("Size"), gap = (int) m.get("Gap");
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2, c = Theme.accent();
        ctx.fill(x - gap - size, y, x - gap, y + 1, c);
        ctx.fill(x + gap + 1, y, x + gap + size + 1, y + 1, c);
        ctx.fill(x, y - gap - size, x + 1, y - gap, c);
        ctx.fill(x, y + gap + 1, x + 1, y + gap + size + 1, c);
    }
}
