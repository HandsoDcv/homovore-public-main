package dev.leonetic.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.leonetic.features.modules.render.SkyboxModule;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

import java.util.EnumMap;
import java.util.Map;

public final class SkyboxRenderer {
    private static final Identifier VERTEX_SHADER = Identifier.fromNamespaceAndPath("homovore", "core/skybox");

    private static final Map<SkyboxModule.Mode, RenderPipeline> PIPELINES = new EnumMap<>(SkyboxModule.Mode.class);
    private static GpuBuffer cachedQuad;
    private static int cachedQuadColor = -1;

    static {
        for (SkyboxModule.Mode mode : SkyboxModule.Mode.values()) {
            PIPELINES.put(mode, buildPipeline(mode));
        }
    }

    private SkyboxRenderer() {
    }

    private static RenderPipeline buildPipeline(SkyboxModule.Mode mode) {
        return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("homovore", "pipeline/skybox_" + mode.name().toLowerCase()))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexShader(VERTEX_SHADER)
                .withFragmentShader(Identifier.fromNamespaceAndPath("homovore", "core/skybox_" + mode.name().toLowerCase()))
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withCull(false)
                .build();
    }

    private static GpuBuffer createQuad(int color) {
        try (ByteBufferBuilder byteBuffer = ByteBufferBuilder.exactlySized(
                DefaultVertexFormat.POSITION_COLOR.getVertexSize() * 4)) {
            BufferBuilder buffer = new BufferBuilder(byteBuffer, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
            buffer.addVertex(-1.0f, -1.0f, 0.0f).setColor(color);
            buffer.addVertex(1.0f, -1.0f, 0.0f).setColor(color);
            buffer.addVertex(1.0f, 1.0f, 0.0f).setColor(color);
            buffer.addVertex(-1.0f, 1.0f, 0.0f).setColor(color);

            try (MeshData mesh = buffer.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "homovore skybox quad",
                        GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer quad(int color) {
        if (cachedQuad != null && !cachedQuad.isClosed() && cachedQuadColor == color) {
            return cachedQuad;
        }

        GpuBuffer replacement = createQuad(color);
        GpuBuffer previous = cachedQuad;
        cachedQuad = replacement;
        cachedQuadColor = color;

        if (previous != null && !previous.isClosed()) {
            previous.close();
        }
        return cachedQuad;
    }

    public static void render(RenderPass pass, SkyboxModule.Mode mode, float r, float g, float b) {
        RenderPipeline pipeline = PIPELINES.get(mode);
        if (pipeline == null) return;

        int color = 0xFF000000
                | (Math.round(Math.min(1f, Math.max(0f, r)) * 255f) << 16)
                | (Math.round(Math.min(1f, Math.max(0f, g)) * 255f) << 8)
                | Math.round(Math.min(1f, Math.max(0f, b)) * 255f);
        GpuBuffer quad = quad(color);

        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);

        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f()));
        pass.setVertexBuffer(0, quad.slice());
        pass.setIndexBuffer(indices.getBuffer(6), indices.type());
        pass.drawIndexed(6, 1, 0, 0, 0);
    }
}
