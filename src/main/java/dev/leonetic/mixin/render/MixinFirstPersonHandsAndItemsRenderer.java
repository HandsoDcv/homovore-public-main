package dev.leonetic.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.leonetic.Homovore;
import dev.leonetic.features.modules.render.CrystalHandModule;
import dev.leonetic.features.modules.render.ViewModelModule;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class MixinFirstPersonHandsAndItemsRenderer {

    @Unique
    private boolean viewModel$scaled;

    @Inject(
            method = "submitHandsWithItems",
            at = @At("HEAD")
    )
    private void homovore$adjustState(float partialTicks, PoseStack poseStack, SubmitNodeCollector collector,
                                      PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state,
                                      CallbackInfo ci) {
        if (ViewModelModule.isActive(m -> m.noSway.getValue())) {
            state.xBob = 0f;
            state.yBob = 0f;
        }
        if (ViewModelModule.isActive(m -> m.oldAnimation.getValue())) {
            state.oldMainHandHeight = state.mainHandHeight;
            state.oldOffHandHeight = state.offHandHeight;
        }
    }

    @Inject(
            method = "submitArmWithItem",
            at = @At("HEAD")
    )
    private void viewModel$push(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state,
                                float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack,
                                float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                                CallbackInfo ci) {
        viewModel$scaled = false;
        ViewModelModule mod = ViewModelModule.getInstance();
        if (mod == null || !mod.isEnabled()) return;
        viewModel$scaled = true;

        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? state.attackHand == InteractionHand.MAIN_HAND ? HumanoidArm.RIGHT : HumanoidArm.LEFT
                : HumanoidArm.LEFT;
        float sign = arm == HumanoidArm.RIGHT ? 1f : -1f;

        poseStack.pushPose();
        poseStack.translate(mod.posX.getValue() * sign, mod.posY.getValue(), mod.posZ.getValue());
        float s = mod.scale.getValue().floatValue();
        poseStack.translate(0.56 * sign, -0.52, -0.72);
        poseStack.scale(s, s, s);
        poseStack.translate(-0.56 * sign, 0.52, 0.72);
    }

    @Inject(
            method = "submitArmWithItem",
            at = @At("RETURN")
    )
    private void viewModel$pop(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state,
                               float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack,
                               float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                               CallbackInfo ci) {
        if (!viewModel$scaled) return;
        viewModel$scaled = false;
        poseStack.popPose();
    }

    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ItemStack crystalHand$modifyRenderedItem(ItemStack original) {
        CrystalHandModule mod = Homovore.moduleManager.getModuleByClass(CrystalHandModule.class);
        if (mod == null || !mod.isEnabled()) return original;
        return mod.getDisplayStack(original);
    }
}
