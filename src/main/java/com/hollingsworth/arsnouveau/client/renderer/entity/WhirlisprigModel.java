package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.animatable.GeoAnimatable;

import com.geckolib.animation.state.AnimationTest;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import javax.annotation.Nullable;

public class WhirlisprigModel<T extends LivingEntity & GeoAnimatable> extends GeoModel<T> {

    @Override
    public void setCustomAnimations(T entity, long uniqueID, @Nullable AnimationTest<T> customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * 0.010453292F);
        head.setRotY(extraData.netHeadYaw() * 0.015453292F);
    }

    @Override
    public Identifier getModelResource(T whirlisprig) {
        return ArsNouveau.prefix( "geo/whirlisprig.geo.json");
    }

    @Override
    public Identifier getTextureResource(T whirlisprig) {
        return ArsNouveau.prefix( "textures/entity/whirlisprig.png");
    }

    @Override
    public Identifier getAnimationResource(T whirlisprig) {
        return ArsNouveau.prefix( "animations/whirlisprig_animations.json");
    }
}
