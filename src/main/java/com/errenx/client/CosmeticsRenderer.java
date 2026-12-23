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

/** Draws the cosmetics on your own player. Model space: -y is up, +z is behind, 1.0 = 16 pixels. */
public class CosmeticsRenderer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

    private static final Identifier WHITE = Identifier.of("errenx", "textures/white.png");
    private static final int GLOW = 0xF000F0;

    public CosmeticsRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float headYaw, float headPitch) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || state.id != mc.player.getId() || state.invisible) return;

        Config config = ErrenxClient.config;
        boolean elytra = state.equippedChestStack.isOf(Items.ELYTRA);

        if (config.cape && !elytra) cape(matrices, queue, light, state.limbSwingAmplitude, state.age, config);
        if (config.wings && !elytra) wings(matrices, queue, state.age, config);
        if (config.halo) halo(matrices, queue, state.age, config);
        if (config.hat) hat(matrices, queue, config);
    }

    private void cape(MatrixStack m, OrderedRenderCommandQueue queue, int light, float speed, float age, Config c) {
        m.push();
        getContextModel().body.applyTransform(m);
        m.translate(0.0f, 0.0f, 0.15f);
        float swing = 8f + Math.min(speed, 1f) * 55f + (float) Math.sin(age * 0.08f) * 3f;
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing));
        queue.submitCustom(m, RenderLayers.entityTranslucent(WHITE), (m2, b) -> {
            int top = 0xFF000000 | c.light();
            int bottom = 0xFF000000 | c.dark();
            quad(m2, b, light,
                    -0.3125f, 0f, 0f, top, 0.3125f, 0f, 0f, top,
                    0.3125f, 1f, 0f, bottom, -0.3125f, 1f, 0f, bottom);
            // the "E" emblem, slightly in front of the cape
            int white = 0xFFFFFFFF;
            rect(m2, b, light, 0.11f, 0.25f, 0.05f, 0.65f, 0.006f, white);
            rect(m2, b, light, 0.05f, 0.25f, -0.13f, 0.32f, 0.006f, white);
            rect(m2, b, light, 0.05f, 0.415f, -0.09f, 0.485f, 0.006f, white);
            rect(m2, b, light, 0.05f, 0.58f, -0.13f, 0.65f, 0.006f, white);
        });
        m.pop();
    }

    private void wings(MatrixStack m, OrderedRenderCommandQueue queue, float age, Config c) {
        float flap = 25f + (float) Math.sin(age * 0.18f) * 18f;
        int inner = 0xE6000000 | c.dark();
        int outer = 0xB4000000 | c.light();
        for (int i = 0; i < 2; i++) {
            final int side = i == 0 ? -1 : 1; // must be final for the lambda
            m.push();
            getContextModel().body.applyTransform(m);
            m.translate(0.08f * side, 0.2f, 0.17f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-flap * side));
            queue.submitCustom(m, RenderLayers.entityTranslucent(WHITE), (m2, b) -> {
                quad(m2, b, GLOW,
                        0f, 0f, 0f, inner, 0.6f * side, -0.45f, 0f, outer,
                        1.05f * side, -0.25f, 0f, outer, 0.45f * side, 0.15f, 0f, inner);
                quad(m2, b, GLOW,
                        0f, 0.02f, 0f, inner, 0.95f * side, -0.05f, 0f, outer,
                        0.6f * side, 0.4f, 0f, outer, 0.2f * side, 0.3f, 0f, inner);
                quad(m2, b, GLOW,
                        0f, 0.08f, 0f, inner, 0.45f * side, 0.38f, 0f, outer,
                        0.3f * side, 0.7f, 0f, outer, 0.05f * side, 0.35f, 0f, inner);
            });
            m.pop();
        }
    }

    private void halo(MatrixStack m, OrderedRenderCommandQueue queue, float age, Config c) {
        m.push();
        getContextModel().head.applyTransform(m);
        m.translate(0f, (c.hat ? -0.98f : -0.72f) + (float) Math.sin(age * 0.1f) * 0.03f, 0f);
        queue.submitCustom(m, RenderLayers.entityTranslucent(WHITE), (m2, b) -> {
            int color = 0xFF000000 | c.light();
            int segments = 32;
            for (int i = 0; i < segments; i++) {
                double a = Math.PI * 2 * i / segments, n = Math.PI * 2 * (i + 1) / segments;
                float x1 = (float) Math.cos(a), z1 = (float) Math.sin(a);
                float x2 = (float) Math.cos(n), z2 = (float) Math.sin(n);
                quad(m2, b, GLOW,
                        x1 * 0.3f, 0f, z1 * 0.3f, color, x2 * 0.3f, 0f, z2 * 0.3f, color,
                        x2 * 0.22f, 0f, z2 * 0.22f, color, x1 * 0.22f, 0f, z1 * 0.22f, color);
            }
        });
        m.pop();
    }

    private void hat(MatrixStack m, OrderedRenderCommandQueue queue, Config c) {
        m.push();
        getContextModel().head.applyTransform(m);
        queue.submitCustom(m, RenderLayers.entityTranslucent(WHITE), (m2, b) -> {
            int tip = 0xD0000000 | c.light();
            int rim = 0xA0000000 | c.dark();
            int segments = 32;
            for (int i = 0; i < segments; i++) {
                double a = Math.PI * 2 * i / segments, n = Math.PI * 2 * (i + 1) / segments;
                float x1 = (float) Math.cos(a) * 0.6f, z1 = (float) Math.sin(a) * 0.6f;
                float x2 = (float) Math.cos(n) * 0.6f, z2 = (float) Math.sin(n) * 0.6f;
                quad(m2, b, GLOW,
                        0f, -0.84f, 0f, tip, x1, -0.54f, z1, rim,
                        x2, -0.54f, z2, rim, 0f, -0.84f, 0f, tip);
            }
        });
        m.pop();
    }

    private static void rect(MatrixStack.Entry e, VertexConsumer b, int light,
                             float x1, float y1, float x2, float y2, float z, int color) {
        quad(e, b, light, x1, y1, z, color, x2, y1, z, color, x2, y2, z, color, x1, y2, z, color);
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
