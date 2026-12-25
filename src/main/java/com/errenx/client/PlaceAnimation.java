package com.errenx.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;

import java.util.ArrayList;
import java.util.List;

/** A box that grows out of the spot where you place something, then fades. */
public final class PlaceAnimation {
    private static final long LENGTH = 350;
    private static final List<Box> BOXES = new ArrayList<>();

    private record Box(BlockPos pos, long start) {}

    private PlaceAnimation() {}

    public static void add(BlockPos pos) {
        if (ErrenxClient.config.placeAnimation) BOXES.add(new Box(pos, System.currentTimeMillis()));
    }

    public static void render(WorldRenderContext context) {
        long now = System.currentTimeMillis();
        BOXES.removeIf(box -> now - box.start() > LENGTH);
        if (BOXES.isEmpty()) return;
        Vec3d camera = context.worldState().cameraRenderState.pos;
        for (Box box : BOXES) {
            float t = (now - box.start()) / (float) LENGTH;
            double half = 0.15 + 0.4 * t;
            int color = (int) (255 * (1 - t)) << 24 | ErrenxClient.config.light();
            VertexRendering.drawOutline(context.matrices(), context.consumers().getBuffer(RenderLayers.lines()),
                    VoxelShapes.cuboid(0.5 - half, 0.5 - half, 0.5 - half, 0.5 + half, 0.5 + half, 0.5 + half),
                    box.pos().getX() - camera.x, box.pos().getY() - camera.y, box.pos().getZ() - camera.z,
                    color, 3.0f);
        }
    }
}
