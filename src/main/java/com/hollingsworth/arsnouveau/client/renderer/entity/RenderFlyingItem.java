package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.EntityFlyingItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

public class RenderFlyingItem extends EntityRenderer<EntityFlyingItem, RenderFlyingItem.State> {
    private final ItemModelResolver items;

    public RenderFlyingItem(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EntityFlyingItem entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        items.updateForNonLiving(state.item, entity.getStack(), ItemDisplayContext.FIXED, entity);
        state.bubble = entity.getEntityData().get(EntityFlyingItem.IS_BUBBLE) ? BubbleRenderer.captureBubble(entity) : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        if (state.bubble != null) {
            BubbleRenderer.submitBubble(state.bubble, pose, collector, camera);
        }
        pose.pushPose();
        if (state.bubble != null) {
            pose.translate(0, 0.5, 0);
        }
        pose.scale(0.35f, 0.35f, 0.35f);
        state.item.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }

    public static class State extends EntityRenderState {
        private final ItemStackRenderState item = new ItemStackRenderState();
        private @Nullable BubbleRenderer.Bubble bubble;
    }
}
