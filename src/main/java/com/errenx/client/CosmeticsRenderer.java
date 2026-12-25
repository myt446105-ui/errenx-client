package com.errenx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Draws the cosmetics on your own player. Model space: -y is up, +z is behind, -x is your right. */
public class CosmeticsRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    private static final Identifier WHITE = Identifier.of("errenx", "textures/white.png");
    private static final int GLOW = 0xF000F0;

    public CosmeticsRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack m, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float headYaw, float headPitch) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || state.id != mc.player.getId() || state.invisible) return;

        Config c = ErrenxClient.config;
        boolean elytra = state.equippedChestStack.isOf(Items.ELYTRA);
        boolean armor = !state.equippedChestStack.isEmpty();
        float age = state.age;

        if (c.cape && !elytra) cape(m, queue, light, state.limbSwingAmplitude, age, armor, c);
        if (c.wings && !elytra) wings(m, queue, age, c);
        if (c.darkAngel) darkAngel(m, queue, age);
        if (c.orbs) orbs(m, queue, age, c);
        if (c.halo) halo(m, queue, age, c);
        if (c.horns) horns(m, queue);
        if (c.hat) hat(m, queue, c);
    }

    private static void submit(MatrixStack m, OrderedRenderCommandQueue queue, Painter painter) {
        queue.submitCustom(m, RenderLayers.entityTranslucent(WHITE), (entry, buffer) -> painter.paint(entry, buffer));
    }

    private interface Painter {
        void paint(MatrixStack.Entry e, VertexConsumer b);
    }

    // ---- cape: eight segments that bend and wave ----

    private void cape(MatrixStack m, OrderedRenderCommandQueue queue, int light, float speed, float age,
                      boolean armor, Config c) {
        final int n = 8;
        final float[] y = new float[n + 1];
        final float[] z = new float[n + 1];
        float run = Math.min(speed, 1f);
        for (int i = 0; i < n; i++) {
            double angle = Math.toRadians(5 + run * 45 + (i / (double) n) * (6 + run * 22)
                    + Math.sin(age * 0.15 - i * 0.7) * (1.5 + run * 5));
            y[i + 1] = y[i] + (float) Math.cos(angle) * 1.05f / n;
            z[i + 1] = z[i] + (float) Math.sin(angle) * 1.05f / n;
        }
        m.push();
        getContextModel().body.applyTransform(m);
        m.translate(0.0f, 0.0f, armor ? 0.2f : 0.14f);
        submit(m, queue, (e, b) -> {
            for (int i = 0; i < n; i++) {
                int top = mix(c.light(), c.dark(), i / (float) n);
                int bottom = mix(c.light(), c.dark(), (i + 1) / (float) n);
                quad(e, b, light,
                        -0.32f, y[i], z[i], top, 0.32f, y[i], z[i], top,
                        0.32f, y[i + 1], z[i + 1], bottom, -0.32f, y[i + 1], z[i + 1], bottom);
            }
            int trim = 0xFFF5F5FA;
            strip(e, b, light, y, z, -0.32f, -0.285f, 0f, 1f, trim);
            strip(e, b, light, y, z, 0.285f, 0.32f, 0f, 1f, trim);
            strip(e, b, light, y, z, -0.285f, 0.285f, 0.95f, 1f, trim);
            // "E" emblem (mirrored in x because you see it from behind)
            strip(e, b, light, y, z, 0.05f, 0.12f, 0.24f, 0.68f, trim);
            strip(e, b, light, y, z, -0.13f, 0.05f, 0.24f, 0.32f, trim);
            strip(e, b, light, y, z, -0.08f, 0.05f, 0.42f, 0.50f, trim);
            strip(e, b, light, y, z, -0.13f, 0.05f, 0.60f, 0.68f, trim);
        });
        m.pop();
    }

    /** A rectangle painted onto the cape: x range, and t from 0 (neck) to 1 (hem). */
    private static void strip(MatrixStack.Entry e, VertexConsumer b, int light, float[] y, float[] z,
                              float x1, float x2, float from, float to, int color) {
        int n = y.length - 1;
        for (int i = 0; i < n; i++) {
            float a = Math.max(from, i / (float) n);
            float d = Math.min(to, (i + 1) / (float) n);
            if (a >= d) continue;
            float fa = a * n - i, fd = d * n - i;
            float ya = y[i] + (y[i + 1] - y[i]) * fa, za = z[i] + (z[i + 1] - z[i]) * fa + 0.006f;
            float yd = y[i] + (y[i + 1] - y[i]) * fd, zd = z[i] + (z[i + 1] - z[i]) * fd + 0.006f;
            quad(e, b, light, x1, ya, za, color, x2, ya, za, color, x2, yd, zd, color, x1, yd, zd, color);
        }
    }

    // ---- feathered wings ----

    private void wings(MatrixStack m, OrderedRenderCommandQueue queue, float age, Config c) {
        float flap = 28f + (float) Math.sin(age * 0.16f) * 17f;
        for (int i = 0; i < 2; i++) {
            final int side = i == 0 ? -1 : 1; // -1 is your right
            final int main;
            final int tip;
            int style = Math.floorMod(c.wingStyle, Config.WING_STYLES.length);
            boolean white = style == 1 || (style == 0 && side == 1);
            final boolean voidWings = style == 4;
            if (voidWings) {
                main = 0xFF0E0E14;
                tip = 0xFF22222E;
            } else if (style == 3) {
                main = 0xFF000000 | c.dark();
                tip = 0xFF000000 | c.light();
            } else {
                main = white ? 0xFFF4F4F8 : 0xFF141419;
                tip = white ? 0xFFBFC2D4 : 0xFF45455A;
            }
            m.push();
            getContextModel().body.applyTransform(m);
            m.translate(0.08f * side, 0.2f, 0.18f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-flap * side));
            if (voidWings) m.scale(1.45f, 1.45f, 1.0f);
            final int covert = voidWings ? 0xFF6A1FD0 : main;
            submit(m, queue, (e, b) -> {
                feathers(e, b, side, 12, 1.0f, 0f, main, tip);      // long flight feathers
                feathers(e, b, side, 10, 0.55f, 0.012f, covert, covert); // short feathers on top
            });
            m.pop();
        }
    }

    private static void feathers(MatrixStack.Entry e, VertexConsumer b, int side, int count, float scale,
                                 float layer, int main, int tip) {
        for (int i = 0; i < count; i++) {
            float t = i / (float) (count - 1);
            // the wing bone rises from the back to an elbow, then drops slightly to the end
            float bx = 1.05f * t * side;
            float by = (float) (-0.5 * Math.sin(t * Math.PI * 0.75));
            float length = (0.32f + 0.55f * t) * scale;
            double lean = 0.1 + 1.15 * t * t;
            float tx = bx + (float) Math.sin(lean) * length * side;
            float ty = by + (float) Math.cos(lean) * length;
            float z = layer + i * 0.0015f;
            float w = 0.075f * side;
            quad(e, b, GLOW,
                    bx - w, by, z, main, bx + w, by - 0.03f, z, main,
                    tx + w * 0.55f, ty - 0.05f, z, tip, tx, ty, z, tip);
        }
    }

    // ---- little dark angel sitting on your right shoulder ----

    private void darkAngel(MatrixStack m, OrderedRenderCommandQueue queue, float age) {
        float bob = (float) Math.sin(age * 0.1f) * 0.012f;
        float flap = (float) Math.sin(age * 0.45f) * 0.06f;
        m.push();
        getContextModel().body.applyTransform(m);
        m.translate(-0.36f, -0.085f + bob, 0.0f);
        submit(m, queue, (e, b) -> {
            int robe = 0xFF17171F, skin = 0xFFB9AFC4, hair = 0xFF08080C, red = 0xFFFF2038;
            box(e, b, -0.055f, -0.09f, -0.04f, 0.055f, 0.04f, 0.04f, robe);      // body
            box(e, b, -0.045f, 0.04f, -0.11f, -0.01f, 0.08f, 0.01f, robe);       // legs
            box(e, b, 0.01f, 0.04f, -0.11f, 0.045f, 0.08f, 0.01f, robe);
            box(e, b, -0.085f, -0.07f, -0.025f, -0.055f, 0.02f, 0.025f, skin);   // arms
            box(e, b, 0.055f, -0.07f, -0.025f, 0.085f, 0.02f, 0.025f, skin);
            box(e, b, -0.075f, -0.24f, -0.07f, 0.075f, -0.09f, 0.07f, skin);     // head
            box(e, b, -0.082f, -0.255f, -0.066f, 0.082f, -0.2f, 0.082f, hair);
            box(e, b, -0.045f, -0.17f, -0.075f, -0.015f, -0.145f, -0.07f, red);  // eyes
            box(e, b, 0.015f, -0.17f, -0.075f, 0.045f, -0.145f, -0.07f, red);
            int halo = 0xFF8B2BFF;
            box(e, b, -0.08f, -0.325f, -0.08f, 0.08f, -0.308f, -0.055f, halo);
            box(e, b, -0.08f, -0.325f, 0.055f, 0.08f, -0.308f, 0.08f, halo);
            box(e, b, -0.08f, -0.325f, -0.055f, -0.055f, -0.308f, 0.055f, halo);
            box(e, b, 0.055f, -0.325f, -0.055f, 0.08f, -0.308f, 0.055f, halo);
            for (int side = -1; side <= 1; side += 2) {                          // wings
                quad(e, b, GLOW,
                        0.03f * side, -0.07f, 0.045f, hair, 0.22f * side, -0.2f - flap, 0.09f, robe,
                        0.19f * side, -0.05f - flap, 0.09f, hair, 0.04f * side, 0.02f, 0.045f, robe);
            }
        });
        m.pop();
    }

    // ---- smaller extras ----

    private void orbs(MatrixStack m, OrderedRenderCommandQueue queue, float age, Config c) {
        submit(m, queue, (e, b) -> {
            for (int i = 0; i < 3; i++) {
                double a = age * 0.08 + Math.PI * 2 * i / 3;
                float x = (float) Math.cos(a) * 0.75f, z = (float) Math.sin(a) * 0.75f;
                float y = 0.55f + (float) Math.sin(age * 0.1 + i * 2) * 0.15f;
                box(e, b, x - 0.045f, y - 0.045f, z - 0.045f, x + 0.045f, y + 0.045f, z + 0.045f,
                        0xFF000000 | c.light());
            }
        });
    }

    private void horns(MatrixStack m, OrderedRenderCommandQueue queue) {
        m.push();
        getContextModel().head.applyTransform(m);
        submit(m, queue, (e, b) -> {
            for (int side = -1; side <= 1; side += 2) {
                box(e, b, side * 0.13f, -0.6f, -0.2f, side * 0.23f, -0.5f, -0.1f, 0xFF4A0A12);
                box(e, b, side * 0.17f, -0.68f, -0.19f, side * 0.25f, -0.6f, -0.11f, 0xFF8E1220);
                box(e, b, side * 0.21f, -0.75f, -0.18f, side * 0.26f, -0.68f, -0.13f, 0xFFD02030);
            }
        });
        m.pop();
    }

    private void halo(MatrixStack m, OrderedRenderCommandQueue queue, float age, Config c) {
        m.push();
        getContextModel().head.applyTransform(m);
        m.translate(0f, (c.hat ? -0.98f : -0.72f) + (float) Math.sin(age * 0.1f) * 0.03f, 0f);
        submit(m, queue, (e, b) -> ring(e, b, 0.3f, 0.22f, 0f, 0f, 0xFF000000 | c.light()));
        m.pop();
    }

    private void hat(MatrixStack m, OrderedRenderCommandQueue queue, Config c) {
        m.push();
        getContextModel().head.applyTransform(m);
        submit(m, queue, (e, b) -> ring(e, b, 0.6f, 0f, -0.54f, -0.84f, c.goldHat ? 0xF0FFC928 : 0xD0000000 | c.light()));
        m.pop();
    }

    private static void ring(MatrixStack.Entry e, VertexConsumer b, float outer, float inner,
                             float outerY, float innerY, int color) {
        int segments = 32;
        for (int i = 0; i < segments; i++) {
            double a = Math.PI * 2 * i / segments, n = Math.PI * 2 * (i + 1) / segments;
            float x1 = (float) Math.cos(a), z1 = (float) Math.sin(a);
            float x2 = (float) Math.cos(n), z2 = (float) Math.sin(n);
            quad(e, b, GLOW,
                    x1 * outer, outerY, z1 * outer, color, x2 * outer, outerY, z2 * outer, color,
                    x2 * inner, innerY, z2 * inner, color, x1 * inner, innerY, z1 * inner, color);
        }
    }

    // ---- shapes ----

    private static void box(MatrixStack.Entry e, VertexConsumer b, float x1, float y1, float z1,
                            float x2, float y2, float z2, int c) {
        int side = mix(c, 0, 0.22f), under = mix(c, 0, 0.4f);
        quad(e, b, GLOW, x1, y1, z1, c, x2, y1, z1, c, x2, y1, z2, c, x1, y1, z2, c);
        quad(e, b, GLOW, x1, y2, z1, under, x2, y2, z1, under, x2, y2, z2, under, x1, y2, z2, under);
        quad(e, b, GLOW, x1, y1, z1, c, x2, y1, z1, c, x2, y2, z1, c, x1, y2, z1, c);
        quad(e, b, GLOW, x1, y1, z2, c, x2, y1, z2, c, x2, y2, z2, c, x1, y2, z2, c);
        quad(e, b, GLOW, x1, y1, z1, side, x1, y1, z2, side, x1, y2, z2, side, x1, y2, z1, side);
        quad(e, b, GLOW, x2, y1, z1, side, x2, y1, z2, side, x2, y2, z2, side, x2, y2, z1, side);
    }

    private static int mix(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t);
        int g = (int) ((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    private static void quad(MatrixStack.Entry e, VertexConsumer b, int light,
                             float x1, float y1, float z1, int c1, float x2, float y2, float z2, int c2,
                             float x3, float y3, float z3, int c3, float x4, float y4, float z4, int c4) {
        vertex(e, b, light, x1, y1, z1, c1, 0f, 0f);
        vertex(e, b, light, x2, y2, z2, c2, 1f, 0f);
        vertex(e, b, light, x3, y3, z3, c3, 1f, 1f);
        vertex(e, b, light, x4, y4, z4, c4, 0f, 1f);
    }

    private static void vertex(MatrixStack.Entry e, VertexConsumer b, int light,
                               float x, float y, float z, int color, float u, float v) {
        b.vertex(e, x, y, z)
                .color(color)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(e, 0f, -1f, 0f);
    }
}
