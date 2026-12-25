package com.errenx.client.mixin;

import com.errenx.client.ErrenxClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Theme colored marks around player names. When and where names show is unchanged. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void errenx$nameTag(Entity entity, EntityRenderState state, float tickProgress, CallbackInfo ci) {
        if (!ErrenxClient.config.nameTags || !(state instanceof PlayerEntityRenderState)
                || state.displayName == null) return;
        int color = ErrenxClient.config.light();
        state.displayName = Text.empty()
                .append(Text.literal("\u2726 ").withColor(color))
                .append(state.displayName)
                .append(Text.literal(" \u2726").withColor(color));
    }
}
