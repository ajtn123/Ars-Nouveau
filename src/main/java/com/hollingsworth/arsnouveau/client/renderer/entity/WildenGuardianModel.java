package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenGuardian;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class WildenGuardianModel extends GeoModel<WildenGuardian> {

    public static final Identifier WARDER_NEUTRAL = ArsNouveau.prefix( "wilden_guardian");
    public static final Identifier TEXT = ArsNouveau.prefix( "textures/entity/wilden_guardian.png");
    public static final Identifier ANIM = ArsNouveau.prefix( "wilden_defender_animations");


    @Override
    public void setCustomAnimations(WildenGuardian entity, long uniqueID, AnimationTest<WildenGuardian> customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * 0.017453292F);
        head.setRotY(extraData.netHeadYaw() * 0.017453292F);

        this.getBone("body_spines_retracted").get().setHidden(entity.isArmored());
        this.getBone("left_arm_spines_retracted").get().setHidden(entity.isArmored());
        this.getBone("right_arm_spines_retracted").get().setHidden(entity.isArmored());
        this.getBone("right_leg_spines_retracted").get().setHidden(entity.isArmored());
        this.getBone("left_leg_spines_retracted").get().setHidden(entity.isArmored());

        this.getBone("body_spines_extended").get().setHidden(!entity.isArmored());
        this.getBone("left_arm_spines_extended").get().setHidden(!entity.isArmored());
        this.getBone("right_arm_spines_extended").get().setHidden(!entity.isArmored());
        this.getBone("right_leg_spines_extended").get().setHidden(!entity.isArmored());
        this.getBone("left_leg_spines_extended").get().setHidden(!entity.isArmored());
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return WARDER_NEUTRAL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return TEXT;
    }

    @Override
    public Identifier getAnimationResource(WildenGuardian wildenStalker) {
        return ANIM;
    }

}