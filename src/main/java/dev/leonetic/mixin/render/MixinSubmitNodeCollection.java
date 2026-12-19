package dev.leonetic.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leonetic.util.render.SeeThroughRender;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SubmitNodeStorage.class)
public abstract class MixinSubmitNodeCollection {

    @Shadow
    public abstract OrderedSubmitNodeCollector order(int order);

    @Inject(method = "submitModel", at = @At("RETURN"))
    private <S> void homovore$cloneModelForSeeThrough(Model<? super S> model, S modelState, PoseStack poseStack,
                                                      RenderType renderType, int lightCoords, int overlayCoords,
                                                      int tintedColor, @Nullable UvMapping uvMapping, int outlineColor,
                                                      CallbackInfo ci) {
        if (!SeeThroughRender.active || SeeThroughRender.cloning) return;
        if (SeeThroughRender.isGlintType(renderType)) return;
        if (renderType.isOutline()) return;

        int sub = SeeThroughRender.cloneSubOrder++;
        SeeThroughRender.cloning = true;
        try {
            RenderType seed = SeeThroughRender.wrapDepthSeed(renderType);
            if (seed != renderType) {
                order(SeeThroughRender.SEED_ORDER_BASE + sub).submitModel(
                        model, modelState, poseStack, seed, lightCoords, overlayCoords, tintedColor, uvMapping, outlineColor);
            }
            RenderType color = SeeThroughRender.wrapColor(renderType);
            if (color != renderType) {
                order(SeeThroughRender.COLOR_ORDER_BASE + sub).submitModel(
                        model, modelState, poseStack, color, lightCoords, overlayCoords, tintedColor, uvMapping, outlineColor);
            }
        } finally {
            SeeThroughRender.cloning = false;
        }
    }
}
