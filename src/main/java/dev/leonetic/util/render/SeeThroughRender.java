package dev.leonetic.util.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.leonetic.mixin.render.RenderSetupAccessor;
import dev.leonetic.mixin.render.RenderTypeAccessor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SeeThroughRender {

    public static final int SEED_ORDER_BASE = 100_000;

    public static final int COLOR_ORDER_BASE = 200_000;

    public static boolean active;

    public static boolean cloning;

    public static int cloneSubOrder;

    private static final ConcurrentHashMap<RenderType, RenderType> SEED_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<RenderType, RenderType> COLOR_CACHE = new ConcurrentHashMap<>();

    private SeeThroughRender() {}

    public static void begin() {
        active = true;
        cloneSubOrder = 0;
    }

    public static void end() {
        active = false;
    }

    public static boolean isGlintType(RenderType type) {
        if (type == null) return false;
        String name = type.toString().toLowerCase(Locale.ROOT);
        return name.contains("glint") || name.contains("foil");
    }

    public static RenderType wrapDepthSeed(RenderType original) {
        if (original == null) return null;
        return SEED_CACHE.computeIfAbsent(original, o ->
                build(o, "seed",
                        new DepthStencilState(CompareOp.GREATER_THAN, true),
                        ColorTargetState.WRITE_NONE, false));
    }

    public static RenderType wrapColor(RenderType original) {
        if (original == null) return null;
        return COLOR_CACHE.computeIfAbsent(original, o ->
                build(o, "color",
                        new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true),
                        ColorTargetState.WRITE_ALL, true));
    }

    /**
     * Rebuilds the render type on top of the vanilla entity pipeline with a different depth state.
     * Only entity-formatted geometry can be rebuilt this way; everything else is left untouched so
     * that unrelated render passes keep working.
     */
    private static RenderType build(RenderType original, String suffix, DepthStencilState depth,
                                    int writeMask, boolean blend) {
        try {
            if (original.format() != DefaultVertexFormat.ENTITY) return original;

            RenderSetup origSetup = ((RenderTypeAccessor) (Object) original).homovore$getState();
            RenderSetupAccessor sa = (RenderSetupAccessor) (Object) origSetup;

            RenderPipeline.Builder pb = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("homovore",
                            "see_through/" + suffix + "/" + Integer.toHexString(((RenderTypeAccessor) (Object) original).homovore$getName().hashCode())))
                    .withDepthStencilState(depth)
                    .withCull(false)
                    .withPolygonMode(original.pipeline().getPolygonMode());

            ColorTargetState target = blend
                    ? new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), GpuFormat.RGBA8_UNORM, writeMask)
                    : new ColorTargetState(Optional.empty(), GpuFormat.RGBA8_UNORM, writeMask);
            pb.withColorTargetState(target);

            RenderPipeline pipeline = pb.build();

            RenderSetup.RenderSetupBuilder b = RenderSetup.builder(pipeline);
            for (Map.Entry<String, RenderSetup.TextureBinding> e : sa.homovore$getTextures().entrySet()) {
                RenderSetup.TextureBinding binding = e.getValue();
                if (binding.sampler() != null) {
                    b.withTexture(e.getKey(), binding.location(), binding.sampler());
                } else {
                    b.withTexture(e.getKey(), binding.location());
                }
            }
            if (sa.homovore$useLightmap()) b.useLightmap();
            if (sa.homovore$useOverlay()) b.useOverlay();
            if (sa.homovore$affectsCrumbling()) b.affectsCrumbling();
            if (sa.homovore$sortOnUpload()) b.sortOnUpload();
            b.setLayeringTransform(sa.homovore$getLayeringTransform());
            b.setTextureTransform(sa.homovore$getTextureTransform());
            b.setOutline(sa.homovore$getOutlineProperty());

            return RenderType.create(((RenderTypeAccessor) (Object) original).homovore$getName() + "_homovore_" + suffix, b.createRenderSetup());
        } catch (Throwable t) {
            return original;
        }
    }
}
