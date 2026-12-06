package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenGuardian;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;

public class WildenGuardianModel extends ArsEntityModel<WildenGuardian> {

    public static final Identifier WARDER_NEUTRAL = ArsNouveau.prefix( "wilden_guardian");
    public static final Identifier TEXT = ArsNouveau.prefix( "textures/entity/wilden_guardian.png");
    public static final Identifier ANIM = ArsNouveau.prefix( "wilden_defender_animations");


    @Override
    protected void capturePose(WildenGuardian entity, GeoRenderState state, BonePose pose) {
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);

        pose.hide("body_spines_retracted", entity.isArmored());
        pose.hide("left_arm_spines_retracted", entity.isArmored());
        pose.hide("right_arm_spines_retracted", entity.isArmored());
        pose.hide("right_leg_spines_retracted", entity.isArmored());
        pose.hide("left_leg_spines_retracted", entity.isArmored());

        pose.hide("body_spines_extended", !entity.isArmored());
        pose.hide("left_arm_spines_extended", !entity.isArmored());
        pose.hide("right_arm_spines_extended", !entity.isArmored());
        pose.hide("right_leg_spines_extended", !entity.isArmored());
        pose.hide("left_leg_spines_extended", !entity.isArmored());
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