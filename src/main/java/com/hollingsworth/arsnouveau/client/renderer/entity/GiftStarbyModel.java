package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.GiftStarbuncle;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import javax.annotation.Nullable;

public class GiftStarbyModel extends GeoModel<GiftStarbuncle> {
    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/gift_starby.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "gift_starby");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "starbuncle_animations");

    @Override
    public void setCustomAnimations(GiftStarbuncle entity, long uniqueID, @Nullable AnimationState customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        if (entity.isTaming())
            return;

        if (customPredicate == null)
            return;
        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * 0.017453292F);
        head.setRotY(extraData.netHeadYaw() * 0.017453292F);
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
