package dev.kyotoao;

import dev.kyotoao.ui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KyotoAO implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("kyotoao");
    public static KeyBinding menuKey, zoomKey;
    private static int saveTimer;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("kyotoao", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kyotoao.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kyotoao.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        Config.load();
        Stats.load();

        HudElementRegistry.addLast(Identifier.of("kyotoao", "hud"),
                (context, tickCounter) -> Hud.render(context));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (context, tickCounter) -> {
            if (Modules.on("crosshair")) Hud.crosshair(context);
            else vanilla.render(context, tickCounter);
        });

        ClientTickEvents.END_CLIENT_TICK.register(KyotoAO::tick);
        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) -> Stats.now.blocks++);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && Modules.on("hitripple")) Effects.ripple(MinecraftClient.getInstance(), entity);
            return ActionResult.PASS;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> { Config.save(); Stats.save(); });
    }

    private static void tick(MinecraftClient client) {
        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new MenuScreen());
        }
        if (client.player == null || client.world == null || client.isPaused()) return;
        Stats.now.tick();
        Hud.tick(client);
        Effects.tick(client);
        if (Modules.on("norain")) client.world.setRainGradient(0f);
        if (++saveTimer >= 1200) { saveTimer = 0; Stats.save(); }
    }
}
