package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import javax.annotation.Nullable;

public class DrygmyModel<T extends LivingEntity & GeoAnimatable> extends GeoModel<T> {

    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/drygmy.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "drygmy");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "drygmy_animations");

    @Override
    public void setCustomAnimations(T entity, long uniqueID, @Nullable AnimationTest<T> customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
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
    public Identifier getAnimationResource(T drygmy) {
        return ANIMATIONS;
    }
}