package dev.leonetic.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leonetic.features.modules.render.NoRenderModule;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class MixinScreenEffectRenderer {
    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void homovore$noFire(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noFire.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
    private static void homovore$noWater(PlayerRenderState.WaterOverlay overlay, PoseStack poseStack, SubmitNodeCollector collector, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noLiquid.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
    private static void homovore$noWall(Identifier atlasLocation, float u0, float v0, float u1, float v1,
                                        PoseStack poseStack, SubmitNodeCollector collector, int color, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noWall.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void homovore$noTotem(PlayerRenderState playerState, PoseStack poseStack, float partialTicks,
                                  SubmitNodeCollector collector, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noTotem.getValue())) {
            ci.cancel();
        }
    }
}
