package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.client.SkyTextureHandler;
import com.hollingsworth.arsnouveau.client.registry.ShaderRegistry;
import com.hollingsworth.arsnouveau.client.renderer.MovingBlockModels;
import com.hollingsworth.arsnouveau.common.block.tile.SkyBlockTile;
import com.hollingsworth.arsnouveau.setup.registry.ModPotions;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SkyBlockRenderer<T extends SkyBlockTile> implements BlockEntityRenderer<T, SkyBlockRenderer.State> {
    public SkyBlockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        var player = Minecraft.getInstance().player;
        state.useSky = !tile.showFacade() && (player == null || !player.hasEffect(ModPotions.MAGIC_FIND_EFFECT));
        var facade = tile.mimicState;
        state.facade = facade != null && facade.getRenderShape() == RenderShape.MODEL
                ? MovingBlockModels.capture(tile.getLevel(), state.blockPos, state.blockPos, facade) : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.useSky && SkyTextureHandler.isReady()) {
            AbstractEndPortalRenderer.submitSpecial(ShaderRegistry.SKY_RENDER_TYPE, pose, collector);
        } else if (state.facade != null) {
            collector.submitMovingBlock(pose, state.facade);
        }
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    public static class State extends BlockEntityRenderState {
        private boolean useSky;
        private @Nullable MovingBlockRenderState facade;

        public boolean usesSky() {
            return useSky;
        }
    }
}
