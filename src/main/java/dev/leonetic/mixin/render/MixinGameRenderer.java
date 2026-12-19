package dev.leonetic.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leonetic.Homovore;
import dev.leonetic.event.impl.render.Render3DEvent;
import dev.leonetic.features.modules.render.NoRenderModule;
import dev.leonetic.util.render.MatrixCapture;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.leonetic.util.traits.Util.EVENT_BUS;
import static dev.leonetic.util.traits.Util.mc;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    @Inject(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;render3dHud(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/OptionsRenderState;Z)V"
            )
    )
    private void homovore$render3d(CallbackInfo ci) {
        CameraRenderState camera = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        if (camera == null) return;

        MatrixCapture.projection = new Matrix4f(camera.projectionMatrix);
        MatrixCapture.view = new Matrix4f(camera.viewRotationMatrix);

        PoseStack stack = new PoseStack();
        stack.mulPose(new Matrix4f(camera.viewRotationMatrix));

        Render3DEvent event = new Render3DEvent(stack,
                mc.gameRenderer.gameRenderState().levelRenderState.worldPartialTicks);
        EVENT_BUS.post(event);
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void homovore$noBob(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noBob.getValue())) {
            ci.cancel();
        }
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void homovore$noTilt(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
        if (NoRenderModule.isActive(m -> m.noTilt.getValue())) {
            ci.cancel();
        }
    }
}
