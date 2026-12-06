package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;


public class StarbuncleModel extends ArsEntityModel<Starbuncle> {

    public static Identifier ANIMATION = ArsNouveau.prefix("starbuncle_animations");
    @Override
    protected void capturePose(Starbuncle entity, GeoRenderState state, BonePose pose) {
        state.addGeckolibData(MODEL_LOCATION, entity.getModel());
        state.addGeckolibData(TEXTURE_LOCATION, entity.getTexture());
        if (entity.partyCarby)
            return;
        pose.hide("basket", !entity.isTamed());

        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return state.getGeckolibData(MODEL_LOCATION);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return state.getGeckolibData(TEXTURE_LOCATION);
    }

    @Override
    public Identifier getAnimationResource(Starbuncle carbuncle) {
        return ANIMATION;
    }
}