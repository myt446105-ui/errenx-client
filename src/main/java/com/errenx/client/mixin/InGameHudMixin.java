package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void errenx$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!ErrenxClient.config.crosshair || !mc.options.getPerspective().isFirstPerson()) return;
        int x = context.getScaledWindowWidth() / 2;
        int y = context.getScaledWindowHeight() / 2;
        int color = 0xFF000000 | ErrenxClient.config.light();
        context.fill(x - 6, y, x - 2, y + 1, color);
        context.fill(x + 3, y, x + 7, y + 1, color);
        context.fill(x, y - 6, x + 1, y - 2, color);
        context.fill(x, y + 3, x + 1, y + 7, color);
        context.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
        ci.cancel();
    }
}
