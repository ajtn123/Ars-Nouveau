package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.api.registry.JarBehaviorRegistry;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.common.block.MobJar;
import com.hollingsworth.arsnouveau.common.block.tile.MobJarTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MobJarRenderer implements BlockEntityRenderer<MobJarTile, MobJarRenderer.State> {
    private final EntityRenderDispatcher entities;

    public MobJarRenderer(BlockEntityRendererProvider.Context context) {
        entities = context.entityRenderer();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MobJarTile tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        state.animals.clear();
        Entity entity = tile.getEntity();
        if (entity == null) return;

        float scale = 0.53125f / Math.max(1, Math.max(entity.getBbWidth(), entity.getBbHeight()));
        if (entity instanceof LightningBolt bolt) {
            if (bolt.level().getGameTime() % 20 == 0) bolt.seed = ClientInfo.ticksInGame;
            scale = 0.0075f;
        }

        state.scale = new Vec3(1, 1, 1);
        state.translation = new Vec3(0.5, 0, 0.5);
        state.usesPartialTick = false;
        state.facing = tile.getBlockState().getValue(MobJar.FACING);
        JarBehaviorRegistry.forEach(entity, behavior -> {
            state.scale = state.scale.add(behavior.scaleOffset(tile));
            state.translation = state.translation.add(behavior.translate(tile));
            state.usesPartialTick |= behavior.shouldUsePartialTicks(tile);
        });
        state.scale = state.scale.scale(scale);

        entity.setDeltaMovement(Vec3.ZERO);
        if (state.usesPartialTick) {
            entity.xo = entity.getX();
            entity.yo = entity.getY();
            entity.zo = entity.getZ();
            entity.xRotO = entity.getXRot();
            entity.yRotO = entity.getYRot();
            if (entity instanceof LivingEntity living) {
                living.yBodyRotO = living.yBodyRot;
                living.yHeadRotO = living.yHeadRot;
            }
        }
        float delta = state.usesPartialTick ? partialTick : 0;
        state.animals.add(capture(entity, delta, state.lightCoords));
        for (Entity passenger : entity.getPassengers()) {
            state.animals.add(capture(passenger, delta, state.lightCoords));
        }
    }

    private EntityRenderState capture(Entity entity, float delta, int light) {
        EntityRenderState state = entities.extractEntity(entity, delta);
        state.lightCoords = light;
        state.shadowPieces.clear();
        return state;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.animals.isEmpty()) return;
        pose.pushPose();
        Vec3 offset = state.translation;
        pose.translate(offset.x, offset.y, offset.z);
        Vec3 scale = state.scale;
        pose.scale((float) scale.x, (float) scale.y, (float) scale.z);
        switch (state.facing) {
            case EAST -> pose.mulPose(Axis.ZP.rotationDegrees(90));
            case WEST -> pose.mulPose(Axis.ZP.rotationDegrees(-90));
            case NORTH -> pose.mulPose(Axis.XP.rotationDegrees(90));
            case SOUTH -> pose.mulPose(Axis.XP.rotationDegrees(-90));
            default -> {}
        }
        pose.mulPose(state.facing.getRotation());
        for (EntityRenderState animal : state.animals) {
            entities.submit(animal, camera, 0, 0, 0, pose, collector);
        }
        pose.popPose();
    }

    public static class State extends BlockEntityRenderState {
        private final List<EntityRenderState> animals = new ArrayList<>();
        private Vec3 translation;
        private Vec3 scale;
        private Direction facing;
        private boolean usesPartialTick;
    }
}
