package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenStalker;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;


public class WildenStalkerModel extends ArsEntityModel<WildenStalker> {

    @Override
    protected void capturePose(WildenStalker entity, GeoRenderState state, BonePose pose) {
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);

        pose.hide("wing_fly_left", !entity.isFlying());
        pose.hide("wing_fly_right", !entity.isFlying());

        pose.hide("wing_run_left", entity.isFlying());
        pose.hide("wing_run_right", entity.isFlying());
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "wilden_stalker");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return ArsNouveau.prefix( "textures/entity/wilden_stalker.png");
    }

    @Override
    public Identifier getAnimationResource(WildenStalker wildenStalker) {
        return ArsNouveau.prefix( "wilden_stalker_animations");
    }

}
