package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.PortalBlock;
import com.hollingsworth.arsnouveau.common.block.tile.PortalTile;
import com.hollingsworth.arsnouveau.setup.config.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class PortalTileRenderer<T extends PortalTile> implements BlockEntityRenderer<T, PortalTileRenderer.State> {
    public PortalTileRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        state.axis = Config.ALTERNATE_PORTAL_RENDER.get() || tile.getBlockState().getValue(PortalBlock.ALTERNATE)
                ? null : tile.isHorizontal ? Direction.Axis.Y : tile.getBlockState().getValue(PortalBlock.AXIS);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.axis == null) return;
        collector.submitCustomGeometry(pose, RenderTypes.endPortal(), (matrix, vertices) -> {
            switch (state.axis) {
                case X -> {
                    vertices.addVertex(matrix, 0, 0, 1);
                    vertices.addVertex(matrix, 1, 0, 1);
                    vertices.addVertex(matrix, 1, 1, 1);
                    vertices.addVertex(matrix, 0, 1, 1);
                    vertices.addVertex(matrix, 0, 1, 0);
                    vertices.addVertex(matrix, 1, 1, 0);
                    vertices.addVertex(matrix, 1, 0, 0);
                    vertices.addVertex(matrix, 0, 0, 0);
                }
                case Z -> {
                    vertices.addVertex(matrix, 1, 1, 0);
                    vertices.addVertex(matrix, 1, 1, 1);
                    vertices.addVertex(matrix, 1, 0, 1);
                    vertices.addVertex(matrix, 1, 0, 0);
                    vertices.addVertex(matrix, 0, 0, 0);
                    vertices.addVertex(matrix, 0, 0, 1);
                    vertices.addVertex(matrix, 0, 1, 1);
                    vertices.addVertex(matrix, 0, 1, 0);
                }
                case Y -> {
                    vertices.addVertex(matrix, 0, 0, 0);
                    vertices.addVertex(matrix, 1, 0, 0);
                    vertices.addVertex(matrix, 1, 0, 1);
                    vertices.addVertex(matrix, 0, 0, 1);
                    vertices.addVertex(matrix, 0, 0.75f, 1);
                    vertices.addVertex(matrix, 1, 0.75f, 1);
                    vertices.addVertex(matrix, 1, 0.75f, 0);
                    vertices.addVertex(matrix, 0, 0.75f, 0);
                }
            }
        });
    }

    public static class State extends BlockEntityRenderState {
        private @Nullable Direction.Axis axis;
    }
}
