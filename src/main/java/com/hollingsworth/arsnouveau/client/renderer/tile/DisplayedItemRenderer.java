package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

abstract class DisplayedItemRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, DisplayedItemRenderer.State> {
    private final ItemModelResolver models;
    private final float rotationSpeed;

    DisplayedItemRenderer(BlockEntityRendererProvider.Context context, float rotationSpeed) {
        this.models = context.itemModelResolver();
        this.rotationSpeed = rotationSpeed;
    }

    protected abstract ItemStack displayStack(T tile);

    protected Vec3 offset(T tile) {
        return new Vec3(0.5, 0.5, 0.5);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        ItemStack stack = displayStack(tile);
        if (stack == null || stack.isEmpty()) {
            state.item.clear();
            return;
        }
        this.models.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null, (int) tile.getBlockPos().asLong());
        state.offset = offset(tile);
        state.rotation = (ClientInfo.ticksInGame + partialTick) * rotationSpeed;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(state.offset.x, state.offset.y, state.offset.z);
        pose.scale(0.5f, 0.5f, 0.5f);
        pose.mulPose(Axis.YP.rotationDegrees(state.rotation));
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    public static class State extends BlockEntityRenderState {
        private final ItemStackRenderState item = new ItemStackRenderState();
        private Vec3 offset;
        private float rotation;
    }
}
