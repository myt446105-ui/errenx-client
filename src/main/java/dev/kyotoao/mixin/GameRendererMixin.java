package dev.kyotoao.mixin;

import dev.kyotoao.KyotoAO;
import dev.kyotoao.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique private float kyotoao$zoom = 1f;
    @Unique private long kyotoao$last = System.nanoTime();

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void kyotoao$applyZoom(Camera camera, float tickProgress, boolean changingFov,
                                   CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return;
        long now = System.nanoTime();
        float step = Math.min(1f, (now - kyotoao$last) / 1.0e9f * 12f);
        kyotoao$last = now;
        boolean zooming = Modules.on("zoom") && KyotoAO.zoomKey.isPressed();
        float target = zooming ? (float) Modules.get("zoom").get("Power") : 1f;
        kyotoao$zoom += (target - kyotoao$zoom) * step;
        cir.setReturnValue(cir.getReturnValueF() / kyotoao$zoom);
    }
}
