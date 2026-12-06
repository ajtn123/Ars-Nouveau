package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenHunter;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;

public class WildenHunterModel extends ArsEntityModel<WildenHunter> {

    @Override
    protected void capturePose(WildenHunter entity, GeoRenderState state, BonePose pose) {
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "wilden_hunter");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return ArsNouveau.prefix( "textures/entity/wilden_hunter.png");
    }

    @Override
    public Identifier getAnimationResource(WildenHunter hunter) {
        return ArsNouveau.prefix( "wilden_hunter_animations");
    }
}
