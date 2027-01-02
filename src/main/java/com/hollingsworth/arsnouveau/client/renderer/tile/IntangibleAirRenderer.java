package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.client.registry.ShaderRegistry;
import com.hollingsworth.arsnouveau.common.block.IntangibleAirBlock;
import com.hollingsworth.arsnouveau.common.block.tile.IntangibleAirTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class IntangibleAirRenderer implements BlockEntityRenderer<IntangibleAirTile, IntangibleAirRenderer.State> {
    public IntangibleAirRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(IntangibleAirTile tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        state.quads.clear();
        var block = Block.stateById(tile.stateID);
        if (!(tile.getLevel() instanceof ClientLevel level) || block.getRenderShape() != RenderShape.MODEL
                || tile.maxLength <= 0 || tile.duration <= 0) return;
        var client = Minecraft.getInstance();
        var model = client.getModelManager().getBlockStateModelSet().get(block);
        var tintSources = client.getBlockColors().getTintSources(block);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(level, state.blockPos, block, RandomSource.create(block.getSeed(state.blockPos)), parts);
        float alpha = Mth.clamp((float) tile.duration / tile.maxLength, 0, 1);
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(state.blockPos.relative(direction)).getBlock() instanceof IntangibleAirBlock) continue;
            for (var part : parts) {
                for (BakedQuad quad : part.getQuads(direction)) {
                    int tintIndex = quad.materialInfo().tintIndex();
                    int color = tintIndex >= 0 && tintIndex < tintSources.size()
                            ? tintSources.get(tintIndex).colorInWorld(block, level, state.blockPos) : -1;
                    state.quads.add(new GhostQuad(quad, ARGB.color(alpha, color)));
                }
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.quads.isEmpty()) return;
        collector.submitCustomGeometry(pose, ShaderRegistry.INTANGIBLE_AIR, (matrix, vertices) -> {
            QuadInstance instance = new QuadInstance();
            instance.setLightCoords(state.lightCoords);
            instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
            for (GhostQuad quad : state.quads) {
                instance.setColor(quad.color());
                vertices.putBakedQuad(matrix, quad.quad(), instance);
            }
        });
    }

    public static class State extends BlockEntityRenderState {
        private final List<GhostQuad> quads = new ArrayList<>();
    }

    private record GhostQuad(BakedQuad quad, int color) {}
}
