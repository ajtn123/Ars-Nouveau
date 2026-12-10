package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.EntityDummy;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class DummyRenderer extends LivingEntityRenderer<EntityDummy, AvatarRenderState, PlayerModel> {
    private final PlayerModel normal;
    private final PlayerModel slim;

    public DummyRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        normal = model;
        slim = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(),
                part -> new PlayerModel(part, false)), context.getEquipmentRenderer()));
        addLayer(new ItemInHandLayer<>(this));
        addLayer(new ArrowLayer<>(this, context));
        addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        addLayer(new WingsLayer<>(this, context.getModelSet(), context.getEquipmentRenderer()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EntityDummy dummy, AvatarRenderState state, float partialTick) {
        super.extractRenderState(dummy, state, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(dummy, state, partialTick, itemModelResolver);
        state.skin = dummy.getDummySkin();
        state.isSpectator = dummy.isSpectator();
        state.arrowCount = dummy.getArrowCount();
        state.id = dummy.getId();
        ArmPose main = armPose(dummy, InteractionHand.MAIN_HAND);
        ArmPose off = main.isTwoHanded() ? (dummy.getOffhandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM)
                : armPose(dummy, InteractionHand.OFF_HAND);
        boolean rightHanded = dummy.getMainArm() == HumanoidArm.RIGHT;
        state.rightArmPose = rightHanded ? main : off;
        state.leftArmPose = rightHanded ? off : main;

        state.fallFlyingTimeInTicks = dummy.getFallFlyingTicks() + partialTick;
        Vec3 direction = dummy.getViewVector(partialTick).horizontal();
        Vec3 movement = dummy.getDeltaMovement().horizontal();
        if (direction.horizontalDistanceSqr() > 0 && movement.horizontalDistanceSqr() > 0) {
            double cos = movement.normalize().dot(direction.normalize());
            double sign = movement.x * direction.z - movement.z * direction.x;
            state.shouldApplyFlyingYRot = true;
            state.flyingYRot = (float) (Math.signum(sign) * Math.acos(Mth.clamp(cos, -1, 1)));
        }
    }

    private static ArmPose armPose(EntityDummy dummy, InteractionHand hand) {
        var stack = dummy.getItemInHand(hand);
        if (stack.isEmpty()) return ArmPose.EMPTY;
        if (dummy.getUsedItemHand() == hand && dummy.getUseItemRemainingTicks() > 0) {
            return switch (stack.getUseAnimation()) {
                case BLOCK -> ArmPose.BLOCK;
                case BOW -> ArmPose.BOW_AND_ARROW;
                case TRIDENT -> ArmPose.THROW_TRIDENT;
                case SPEAR -> ArmPose.SPEAR;
                case CROSSBOW -> ArmPose.CROSSBOW_CHARGE;
                default -> ArmPose.ITEM;
            };
        }
        return !dummy.swinging && stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack) ? ArmPose.CROSSBOW_HOLD : ArmPose.ITEM;
    }

    @Override
    public void submit(AvatarRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        model = state.skin.model() == PlayerModelType.SLIM ? slim : normal;
        super.submit(state, pose, collector, camera);
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return state.skin.body().texturePath();
    }

    @Override
    public Vec3 getRenderOffset(AvatarRenderState state) {
        Vec3 offset = super.getRenderOffset(state);
        return state.isCrouching ? offset.add(0, -0.125, 0) : offset;
    }

    @Override
    protected boolean shouldShowName(EntityDummy dummy, double distance) {
        return dummy.shouldShowName() && super.shouldShowName(dummy, distance);
    }

    @Override
    protected boolean shouldRenderLayers(AvatarRenderState state) {
        return !state.isSpectator;
    }

    @Override
    protected void scale(AvatarRenderState state, PoseStack pose) {
        pose.scale(0.9375f, 0.9375f, 0.9375f);
    }

    @Override
    protected void setupRotations(AvatarRenderState state, PoseStack pose, float bodyRot, float scale) {
        super.setupRotations(state, pose, bodyRot, scale);
        if (state.isFallFlying) {
            if (!state.isAutoSpinAttack) {
                pose.mulPose(Axis.XP.rotationDegrees(state.fallFlyingScale() * (-90 - state.xRot)));
            }
            if (state.shouldApplyFlyingYRot) {
                pose.mulPose(Axis.YP.rotation(state.flyingYRot));
            }
        } else if (state.swimAmount > 0) {
            float target = state.isInWater ? -90 - state.xRot : -90;
            pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(state.swimAmount, 0, target)));
            if (state.isVisuallySwimming) pose.translate(0, -1, 0.3);
        }
    }
    public static final class State extends AvatarRenderState {}
}
