package com.errenx.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErrenxClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("Errenx");
    public static Config config = new Config();
    public static KeyBinding zoomKey;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        FabricLoader.getInstance().getModContainer("errenx").ifPresent(mod -> {
            for (String[] pack : new String[][]{{"purple", "Errenx CPvP (purple)"},
                    {"crimson", "Errenx Crimson"}, {"ice", "Errenx Ice"}}) {
                ResourceLoader.registerBuiltinPack(Identifier.of("errenx", pack[0]), mod,
                        Text.literal(pack[1]), PackActivationType.NORMAL);
            }
            ResourceLoader.registerBuiltinPack(Identifier.of("errenx", "knife"), mod,
                    Text.literal("Errenx Knife"), PackActivationType.DEFAULT_ENABLED);
            ResourceLoader.registerBuiltinPack(Identifier.of("errenx", "crystals"), mod,
                    Text.literal("Errenx Crystals"), PackActivationType.DEFAULT_ENABLED);
        });
        AutoBuilder.register();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("errenx", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.errenx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.errenx.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        Freelook.key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.errenx.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        // A burst of sparkles where you place a block.
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient() && !player.isSpectator()
                    && (player.getStackInHand(hand).getItem() instanceof BlockItem
                    || player.getStackInHand(hand).isOf(Items.END_CRYSTAL))) {
                BlockPos pos = hit.getBlockPos().offset(hit.getSide());
                PlaceAnimation.add(pos);
                for (int i = 0; config.placeEffect && i < 16; i++) {
                    world.addParticleClient(ParticleTypes.END_ROD,
                            pos.getX() + (i & 1), pos.getY() + (i >> 1 & 1), pos.getZ() + (i >> 2 & 1),
                            0.0, i < 8 ? 0.01 : 0.04, 0.0);
                }
            }
            return ActionResult.PASS;
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityType.PLAYER && renderer instanceof PlayerEntityRenderer<?> player) {
                helper.register(new CosmeticsRenderer(player));
            }
        });

        HudElementRegistry.addLast(Identifier.of("errenx", "hud"), (draw, tickCounter) -> {
            if (!MinecraftClient.getInstance().options.hudHidden) Effects.haze(draw);
            PvpHud.render(draw);
        });

        // Purely visual: extra particles on your screen when you hit something.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && !player.isSpectator()) {
                PvpHud.onHit(entity);
                Effects.hitSplash(entity);
            }
            if (world.isClient() && config.hitParticles && !player.isSpectator()) {
                for (int i = 0; i < 12; i++) {
                    world.addParticleClient(ParticleTypes.ENCHANTED_HIT,
                            entity.getParticleX(0.6), entity.getRandomBodyY(), entity.getParticleZ(0.6),
                            0.0, 0.1, 0.0);
                }
            }
            return ActionResult.PASS;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(PlaceAnimation::render);

        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> {
            if (!config.blockOutline) return true;
            Vec3d camera = context.worldState().cameraRenderState.pos;
            BlockPos pos = outline.pos();
            VertexRendering.drawOutline(context.matrices(), context.consumers().getBuffer(RenderLayers.lines()),
                    outline.shape(), pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z,
                    0xFF000000 | config.light(), 2.5f);
            return false; // skip the vanilla black outline
        });
    }

    private void tick(MinecraftClient mc) {
        PvpHud.tick(mc);
        Effects.tick(mc);
        Freelook.tick(mc);
        while (menuKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new ErrenxScreen(menuKey));
        }
        if (config.trail && mc.player != null && mc.world != null && !mc.isPaused()
                && !mc.player.isInvisible() && !mc.player.isSpectator()
                && mc.player.getVelocity().horizontalLengthSquared() > 0.01) {
            mc.world.addParticleClient(ParticleTypes.END_ROD,
                    mc.player.getParticleX(0.5), mc.player.getY() + 0.1, mc.player.getParticleZ(0.5),
                    0.0, 0.0, 0.0);
        }
    }
}
