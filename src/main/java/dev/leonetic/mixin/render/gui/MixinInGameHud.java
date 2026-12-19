package dev.leonetic.mixin.render.gui;

import dev.leonetic.event.impl.render.Render2DEvent;
import dev.leonetic.features.modules.render.NoRenderModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.leonetic.util.traits.Util.EVENT_BUS;

@Mixin(Hud.class)
public abstract class MixinInGameHud {

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    public void render(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) return;

        Render2DEvent event = new Render2DEvent(context, tickCounter.getGameTimeDeltaPartialTick(true));
        EVENT_BUS.post(event);
    }

    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    private void homovore$noPotions(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noPotIcon.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void homovore$noCrosshair(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noCrosshair.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
    private void homovore$noItemName(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noItemName.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void homovore$noPortal(GuiGraphicsExtractor context, float alpha, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noPortal.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractVignette", at = @At("HEAD"), cancellable = true)
    private void homovore$noVignette(GuiGraphicsExtractor context, Entity entity, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noVignette.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
    private void homovore$noNausea(GuiGraphicsExtractor context, float distortionStrength, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noNausea.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "extractTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void homovore$noCameraOverlay(GuiGraphicsExtractor context, Identifier texture, float alpha, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noPowderedSnow.getValue())
                && texture != null && texture.getPath().contains("powder_snow")) {
            ci.cancel();
        }
        if (NoRenderModule.isActive(m -> m.noPumpkin.getValue())
                && texture != null && texture.getPath().contains("pumpkin")) {
            ci.cancel();
        }
    }

    @Inject(method = "extractSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    private void homovore$noSpyglass(GuiGraphicsExtractor context, float scale, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noPowderedSnow.getValue())) {
            ci.cancel();
        }
    }
}
