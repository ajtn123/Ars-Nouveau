package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.Alakarkinos;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.model.GeoModel;

public class AlakarkinosModel extends GeoModel<Alakarkinos> {
    public static Identifier MODEL = ArsNouveau.prefix("alakarkinos");
    public static Identifier TEXTURE = ArsNouveau.prefix("textures/entity/alakarkinos.png");
    public static Identifier ANIMATION = ArsNouveau.prefix("alakarkinos");


    @Override
    public void setCustomAnimations(Alakarkinos animatable, long instanceId, AnimationTest<Alakarkinos> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        this.getBone("sea_bunny").get().setHidden(animatable.getEntityData().get(Alakarkinos.HAS_HAT));
        this.getBone("hat").get().setHidden(!animatable.getEntityData().get(Alakarkinos.HAS_HAT));
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(Alakarkinos animatable) {
        return ANIMATION;
    }
}
