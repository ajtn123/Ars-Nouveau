package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.client.renderer.MovingBlockModels;
import com.hollingsworth.arsnouveau.setup.registry.ModPotions;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

abstract class MimicBlockRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, MimicBlockRenderer.State> {
    protected abstract @Nullable BlockState displayState(T tile, boolean magicFind);

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        var player = Minecraft.getInstance().player;
        var block = displayState(tile, player != null && player.hasEffect(ModPotions.MAGIC_FIND_EFFECT));
        state.model = block != null && block.getRenderShape() == RenderShape.MODEL
                ? MovingBlockModels.capture(tile.getLevel(), state.blockPos, state.blockPos, block) : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.model != null) {
            collector.submitMovingBlock(pose, state.model);
        }
    }

    @Override
    public int getViewDistance() {
        return 68;
    }

    public static class State extends BlockEntityRenderState {
        private @Nullable MovingBlockRenderState model;
    }
}
