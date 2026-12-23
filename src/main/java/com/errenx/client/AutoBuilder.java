package com.errenx.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayDeque;
import java.util.UUID;

/** Builds simple structures block by block. Single-player creative worlds only. */
public final class AutoBuilder {
    private static final int BLOCKS_PER_TICK = 4;
    // Only touched on the server thread.
    private static final ArrayDeque<BlockPos> QUEUE = new ArrayDeque<>();
    private static ServerWorld world;
    private static BlockState material;

    private AutoBuilder() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommandManager.literal("build");
            for (String shape : new String[]{"house", "tower", "wall", "platform"}) {
                root.then(ClientCommandManager.literal(shape).executes(context -> start(context.getSource(), shape)));
            }
            root.then(ClientCommandManager.literal("stop").executes(context -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.getServer() != null) mc.getServer().execute(QUEUE::clear);
                context.getSource().sendFeedback(Text.literal("Building stopped."));
                return 1;
            }));
            dispatcher.register(root);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (int i = 0; i < BLOCKS_PER_TICK && !QUEUE.isEmpty(); ) {
                BlockPos pos = QUEUE.poll();
                // Never overwrite existing blocks.
                if (world.getBlockState(pos).isReplaceable()) {
                    world.setBlockState(pos, material);
                    i++;
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            QUEUE.clear();
            world = null;
        });
    }

    private static int start(FabricClientCommandSource source, String shape) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.isInSingleplayer() || mc.getServer() == null) {
            source.sendError(Text.literal("The builder only works in single-player."));
            return 0;
        }
        UUID id = source.getPlayer().getUuid();
        mc.getServer().execute(() -> {
            ServerPlayerEntity player = mc.getServer().getPlayerManager().getPlayer(id);
            if (player == null) return;
            if (!player.isCreative()) {
                player.sendMessage(Text.literal("Switch to Creative mode to use the builder."));
                return;
            }
            world = (ServerWorld) player.getEntityWorld();
            material = player.getMainHandStack().getItem() instanceof BlockItem item
                    ? item.getBlock().getDefaultState()
                    : Blocks.OAK_PLANKS.getDefaultState();
            QUEUE.clear();
            plan(shape, player.getBlockPos(), player.getHorizontalFacing());
            player.sendMessage(Text.literal("Building " + shape + "... (/build stop to cancel)"));
        });
        return 1;
    }

    private static void plan(String shape, BlockPos origin, Direction forward) {
        int width = switch (shape) { case "house" -> 7; case "tower" -> 5; case "wall" -> 15; default -> 11; };
        int depth = switch (shape) { case "wall" -> 1; default -> width; };
        int height = switch (shape) { case "house", "wall" -> 4; case "tower" -> 10; default -> 1; };
        Direction right = forward.rotateYClockwise();
        BlockPos corner = origin.offset(forward, 2).offset(right, -(width / 2));

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    boolean edge = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
                    boolean hollow = shape.equals("house") || shape.equals("tower");
                    boolean door = hollow && z == 0 && x == width / 2 && y < 2;
                    if ((hollow && !edge) || door) continue;
                    QUEUE.add(corner.offset(right, x).offset(forward, z).up(y));
                }
            }
        }
        if (shape.equals("house")) { // flat roof
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < depth; z++) {
                    QUEUE.add(corner.offset(right, x).offset(forward, z).up(height));
                }
            }
        }
    }
}
