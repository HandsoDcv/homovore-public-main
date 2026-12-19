package dev.leonetic.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import dev.leonetic.features.modules.render.SkyboxModule;
import dev.leonetic.util.render.SkyboxRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import org.joml.Vector3fc;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class MixinSkyRenderer {

    @Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
    private void homovore$replaceSky(RenderPass renderPass, Vector3fc skyColor, CallbackInfo ci) {
        SkyboxModule module = SkyboxModule.getInstance();
        if (module != null && module.isEnabled()) {
            java.awt.Color c = module.auroraColor.getValue();
            SkyboxRenderer.render(renderPass, module.mode.getValue(),
                    c.getRed() / 255.0f, c.getGreen() / 255.0f, c.getBlue() / 255.0f);
            ci.cancel();
        }
    }

    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"), cancellable = true)
    private void homovore$cancelCelestial(RenderPass renderPass, PoseStack poseStack, float sunAngle, float moonAngle,
                                          float starAngle, net.minecraft.world.level.MoonPhase moonPhase,
                                          float rainBrightness, float starBrightness, CallbackInfo ci) {
        if (SkyboxModule.isActive(m -> m.replaceCelestial.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSunriseAndSunset", at = @At("HEAD"), cancellable = true)
    private void homovore$cancelSunrise(RenderPass renderPass, PoseStack poseStack, float sunAngle,
                                        Vector4fc color, CallbackInfo ci) {
        if (SkyboxModule.isActive(m -> m.replaceCelestial.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "renderDarkDisc", at = @At("HEAD"), cancellable = true)
    private void homovore$cancelDarkDisc(RenderPass renderPass, CallbackInfo ci) {
        if (SkyboxModule.isActive(m -> m.replaceCelestial.getValue())) {
            ci.cancel();
        }
    }
}
