package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenHunter;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class WildenHunterModel extends GeoModel<WildenHunter> {

    @Override
    public void setCustomAnimations(WildenHunter entity, long uniqueID, AnimationTest<WildenHunter> customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * 0.017453292F);
        head.setRotY(extraData.netHeadYaw() * 0.017453292F);
    }

    @Override
    public Identifier getModelResource(WildenHunter hunter) {
        return ArsNouveau.prefix( "geo/wilden_hunter.geo.json");
    }

    @Override
    public Identifier getTextureResource(WildenHunter hunter) {
        return ArsNouveau.prefix( "textures/entity/wilden_hunter.png");
    }

    @Override
    public Identifier getAnimationResource(WildenHunter hunter) {
        return ArsNouveau.prefix( "animations/wilden_hunter_animations.json");
    }
}
