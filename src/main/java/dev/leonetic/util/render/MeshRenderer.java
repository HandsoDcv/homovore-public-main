package dev.leonetic.util.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.leonetic.util.traits.Util;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Minimal immediate-mode renderer for client geometry. Builds a mesh with a
 * {@link com.mojang.blaze3d.vertex.BufferBuilder} and submits it to the main render target
 * through a single render pass, mirroring the shape of the vanilla debug renderers.
 */
public final class MeshRenderer implements Util {

    private MeshRenderer() {}

    public static void draw(MeshData mesh, RenderPipeline pipeline, PoseStack poseStack) {
        draw(mesh, pipeline, poseStack, true);
    }

    public static void draw(MeshData mesh, RenderPipeline pipeline, PoseStack poseStack, boolean withDepth) {
        MeshData.DrawState state = mesh.drawState();
        if (state.indexCount() <= 0) return;

        RenderTarget target = mc.gameRenderer.mainRenderTarget();
        if (target == null) return;

        Matrix4f pose = poseStack != null ? poseStack.last().pose() : null;
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        if (pose != null) stack.mul(pose);

        try {
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            GpuBufferSlice vertices = encoder.transientMemory()
                    .uploadGpu(mesh.vertexBuffer(), state.format().getVertexSize(), GpuBuffer.USAGE_VERTEX);

            if (withDepth && target.getDepthTextureView() != null) {
                try (RenderPass pass = encoder.createRenderPass(() -> "homovore mesh",
                        target.getColorTextureView(), Optional.empty(),
                        target.getDepthTextureView(), OptionalDouble.empty())) {
                    submit(pass, pipeline, vertices, state);
                }
            } else {
                try (RenderPass pass = encoder.createRenderPass(() -> "homovore mesh",
                        target.getColorTextureView(), Optional.empty())) {
                    submit(pass, pipeline, vertices, state);
                }
            }
        } finally {
            stack.popMatrix();
        }
    }

    private static void submit(RenderPass pass, RenderPipeline pipeline, GpuBufferSlice vertices, MeshData.DrawState state) {
        RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(state.primitiveTopology());
        GpuBuffer indices = sequential.getBuffer(state.indexCount());

        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
        RenderSystem.bindDefaultUniforms(pass);
        pass.setVertexBuffer(0, vertices);
        pass.setIndexBuffer(indices, sequential.type());
        pass.drawIndexed(state.indexCount(), 1, 0, 0, 0);
    }
}
