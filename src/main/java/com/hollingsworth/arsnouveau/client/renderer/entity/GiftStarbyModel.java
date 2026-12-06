package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.GiftStarbuncle;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;


public class GiftStarbyModel extends ArsEntityModel<GiftStarbuncle> {
    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/gift_starby.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "gift_starby");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "starbuncle_animations");

    @Override
    protected void capturePose(GiftStarbuncle entity, GeoRenderState state, BonePose pose) {
        if (entity.isTaming())
            return;

        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return NORMAL_MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return WILD_TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(GiftStarbuncle drygmy) {
        return ANIMATIONS;
    }
}
