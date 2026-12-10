package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.client.renderer.MovingBlockModels;
import com.hollingsworth.arsnouveau.common.entity.EnchantedFallingBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;

public class EnchantedFallingBlockRenderer<T extends EnchantedFallingBlock> extends EntityRenderer<T, EnchantedFallingBlockRenderer.State> {
    public EnchantedFallingBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        return entity.getBlockState() != entity.level().getBlockState(entity.blockPosition())
                && super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
        state.block = MovingBlockModels.capture(entity.level(), pos, entity.getStartPos(), entity.getBlockState());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.block.blockState.getRenderShape() == RenderShape.MODEL) {
            pose.pushPose();
            pose.translate(-0.5, 0, -0.5);
            collector.submitMovingBlock(pose, state.block);
            pose.popPose();
            super.submit(state, pose, collector, camera);
        }
    }

    public static class State extends EntityRenderState {
        private MovingBlockRenderState block;
    }
}
