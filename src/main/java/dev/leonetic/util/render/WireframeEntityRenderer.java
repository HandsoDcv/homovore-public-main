package dev.leonetic.util.render;

import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import dev.leonetic.util.traits.Util;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws a lightweight wireframe box around entities. The old implementation captured the real
 * model geometry through the render-state pipeline; with 26.3 that path is no longer available,
 * so this uses the entity bounding box, which keeps the module visually meaningful and cheap.
 */
public final class WireframeEntityRenderer implements Util {

    private WireframeEntityRenderer() {}

    public static List<float[][]> render(
            PoseStack eventStack,
            Entity entity,
            Vec3 pos,
            List<float[][]> quads,
            float partialTick,
            Color sideColor,
            Color lineColor,
            float lineWidth) {

        if (quads == null || quads.isEmpty()) {
            quads = boxQuads(entity);
        }
        if (quads.isEmpty()) return quads;

        Vec3 cam = mc.gameRenderer.mainCamera().position();
        float dx = (float) (pos.x - cam.x());
        float dy = (float) (pos.y - cam.y());
        float dz = (float) (pos.z - cam.z());

        eventStack.pushPose();
        eventStack.translate(dx, dy, dz);

        if (sideColor.getAlpha() > 0) {
            int vertexSize = DefaultVertexFormat.POSITION_COLOR.getVertexSize();
            int color = sideColor.getRGB();
            try (ByteBufferBuilder byteBuffer = ByteBufferBuilder.exactlySized(vertexSize * quads.size() * 4)) {
                BufferBuilder fill = new BufferBuilder(byteBuffer, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
                for (float[][] q : quads) {
                    for (float[] v : q) {
                        fill.addVertex(eventStack.last(), v[0], v[1], v[2]).setColor(color);
                    }
                }
                try (MeshData mesh = fill.buildOrThrow()) {
                    MeshRenderer.draw(mesh, Pipelines.GLOBAL_QUADS_PIPELINE, null);
                }
            }
        }

        for (float[][] q : quads) {
            for (int i = 0; i < 4; i++) {
                float[] v1 = q[i];
                float[] v2 = q[(i + 1) % 4];
                Gizmos.line(
                        new Vec3(pos.x + v1[0], pos.y + v1[1], pos.z + v1[2]),
                        new Vec3(pos.x + v2[0], pos.y + v2[1], pos.z + v2[2]),
                        lineColor.getRGB(), lineWidth).setAlwaysOnTop();
            }
        }

        eventStack.popPose();
        return quads;
    }

    private static List<float[][]> boxQuads(Entity entity) {
        AABB box = entity.getBoundingBox();
        float x0 = (float) (box.minX - entity.getX());
        float x1 = (float) (box.maxX - entity.getX());
        float y0 = (float) (box.minY - entity.getY());
        float y1 = (float) (box.maxY - entity.getY());
        float z0 = (float) (box.minZ - entity.getZ());
        float z1 = (float) (box.maxZ - entity.getZ());

        List<float[][]> quads = new ArrayList<>(6);
        quads.add(new float[][]{{x0, y0, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}});
        quads.add(new float[][]{{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}});
        quads.add(new float[][]{{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}});
        quads.add(new float[][]{{x0, y0, z1}, {x0, y1, z1}, {x1, y1, z1}, {x1, y0, z1}});
        quads.add(new float[][]{{x0, y0, z0}, {x0, y1, z0}, {x0, y1, z1}, {x0, y0, z1}});
        quads.add(new float[][]{{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z1}, {x1, y1, z0}});
        return quads;
    }
}
