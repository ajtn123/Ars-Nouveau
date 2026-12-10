package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.LargeSourceJar;
import com.hollingsworth.arsnouveau.common.block.tile.LargeSourceJarTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class LargeSourceJarRenderer implements BlockEntityRenderer<LargeSourceJarTile, LargeSourceJarRenderer.State> {
    private static final Identifier SOURCE = ArsNouveau.prefix("block/mana_still");
    private static final int UNIT_PIXELS = 48;
    private static final float MIN = -6 / 16F;
    private static final float MAX = 22 / 16F;

    public LargeSourceJarRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LargeSourceJarTile tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        long capacity = tile.getMaxSourceLong();
        long source = tile.getSourceLong();
        state.sprite = null;
        if (source <= 0 || capacity <= 0) {
            return;
        }
        int unitOffset = (tile.getBlockPos().getY() - tile.columnOrigin().getY()) * 16;
        long units = capacity / LargeSourceJar.UNIT_CAPACITY;
        long fillSpan = units * UNIT_PIXELS - LargeSourceJar.BASE_PIXELS - LargeSourceJar.TOP_PIXELS;
        long surface = Math.max(LargeSourceJar.BASE_PIXELS + 1, LargeSourceJar.BASE_PIXELS + source * fillSpan / capacity);
        int top = Math.clamp(surface - unitOffset, 0, UNIT_PIXELS);
        int bottom = unitOffset == 0 ? LargeSourceJar.BASE_PIXELS : 0;
        if (top <= bottom) {
            return;
        }
        state.bottom = (bottom - 16) / 16F;
        state.top = (top - 16) / 16F;
        state.surface = surface <= (long) unitOffset + UNIT_PIXELS;
        state.sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(SOURCE);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.sprite == null) {
            return;
        }
        collector.submitCustomGeometry(pose, RenderTypes.translucentMovingBlock(), (matrix, target) -> {
            VertexConsumer vertices = state.sprite.wrap(target);
            float low = state.bottom;
            float high = state.top;
            int light = state.lightCoords;
            vertexFace(vertices, matrix, light, Direction.NORTH, MAX, low, MIN, MIN, low, MIN, MIN, high, MIN, MAX, high, MIN);
            vertexFace(vertices, matrix, light, Direction.SOUTH, MIN, low, MAX, MAX, low, MAX, MAX, high, MAX, MIN, high, MAX);
            vertexFace(vertices, matrix, light, Direction.WEST, MIN, low, MIN, MIN, low, MAX, MIN, high, MAX, MIN, high, MIN);
            vertexFace(vertices, matrix, light, Direction.EAST, MAX, low, MAX, MAX, low, MIN, MAX, high, MIN, MAX, high, MAX);
            if (state.surface) {
                vertexFace(vertices, matrix, light, Direction.UP, MIN, high, MAX, MAX, high, MAX, MAX, high, MIN, MIN, high, MIN);
            }
        });
    }

    private static void vertexFace(VertexConsumer vertices, PoseStack.Pose matrix, int light, Direction direction,
                                   float x0, float y0, float z0, float x1, float y1, float z1,
                                   float x2, float y2, float z2, float x3, float y3, float z3) {
        var normal = direction.getUnitVec3f();
        vertex(vertices, matrix, light, normal, x0, y0, z0, 0, 1);
        vertex(vertices, matrix, light, normal, x1, y1, z1, 1, 1);
        vertex(vertices, matrix, light, normal, x2, y2, z2, 1, 0);
        vertex(vertices, matrix, light, normal, x3, y3, z3, 0, 0);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose matrix, int light, org.joml.Vector3fc normal,
                               float x, float y, float z, float u, float v) {
        vertices.addVertex(matrix, x, y, z).setColor(-1).setUv(u, v).setLight(light).setNormal(matrix, normal);
    }

    @Override
    public AABB getRenderBoundingBox(LargeSourceJarTile tile) {
        var core = tile.getBlockPos();
        return new AABB(core).inflate(1);
    }

    public static final class State extends BlockEntityRenderState {
        private TextureAtlasSprite sprite;
        private float bottom;
        private float top;
        private boolean surface;
    }
}
