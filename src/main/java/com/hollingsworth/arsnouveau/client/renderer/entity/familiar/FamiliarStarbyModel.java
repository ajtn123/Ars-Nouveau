package com.hollingsworth.arsnouveau.client.renderer.entity.familiar;

import com.hollingsworth.arsnouveau.client.renderer.entity.ArsEntityModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarStarbuncle;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;


public class FamiliarStarbyModel<T extends FamiliarStarbuncle> extends ArsEntityModel<T> {

    @Override
    protected void capturePose(T entity, GeoRenderState state, BonePose pose) {
        state.addGeckolibData(MODEL_LOCATION, entity.getModel());
        state.addGeckolibData(TEXTURE_LOCATION, entity.getTexture());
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
    public Identifier getAnimationResource(FamiliarStarbuncle carbuncle) {
        return ArsNouveau.prefix( "starbuncle_animations");
    }

}
