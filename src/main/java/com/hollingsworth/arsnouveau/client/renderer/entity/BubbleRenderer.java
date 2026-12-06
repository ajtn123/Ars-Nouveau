package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.BubbleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;

public class BubbleRenderer extends EntityRenderer<BubbleEntity, BubbleRenderer.State> {
    public static final Identifier TEXTURE = ArsNouveau.prefix("textures/entity/bubble.png");
    private static final Identifier[] POP_TEXTURES = {
            ArsNouveau.prefix("textures/entity/bubble_pop1.png"),
            ArsNouveau.prefix("textures/entity/bubble_pop2.png"),
            ArsNouveau.prefix("textures/entity/bubble_pop3.png"),
            ArsNouveau.prefix("textures/entity/bubble_pop4.png"),
            ArsNouveau.prefix("textures/entity/bubble_pop5.png")
    };

    public BubbleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BubbleEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bubble = captureBubble(entity);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        submitBubble(state.bubble, pose, collector, camera);
    }

    static Bubble captureBubble(Entity entity) {
        var passenger = entity.getFirstPassenger();
        float y = passenger == null ? 0.25f : entity.getBbHeight();
        float diameter = passenger == null ? 2f : 3f * passenger.getBbWidth() / entity.getBbWidth();
        Identifier texture = TEXTURE;
        if (entity instanceof BubbleEntity bubble && bubble.poppingTicks > 0) {
            texture = POP_TEXTURES[Math.min(bubble.poppingTicks, POP_TEXTURES.length) - 1];
        }
        return new Bubble(y, diameter, texture);
    }

    static void submitBubble(Bubble bubble, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, bubble.y(), 0);
        pose.mulPose(camera.orientation);
        float scale = 0.025f * bubble.diameter();
        pose.scale(scale, -scale, scale);
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(bubble.texture(), false), (matrix, vertices) -> {
            vertex(matrix, vertices, -8, -8, 0, 0);
            vertex(matrix, vertices, -8, 8, 0, 1);
            vertex(matrix, vertices, 8, 8, 1, 1);
            vertex(matrix, vertices, 8, -8, 1, 0);
        });
        pose.popPose();
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vertices, float x, float y, float u, float v) {
        vertices.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 0, 1);
    }

    public static class State extends EntityRenderState {
        private Bubble bubble;
    }

    record Bubble(float y, float diameter, Identifier texture) {}
}
