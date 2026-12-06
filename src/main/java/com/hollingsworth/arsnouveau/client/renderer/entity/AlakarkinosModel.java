package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.Alakarkinos;
import net.minecraft.resources.Identifier;

public class AlakarkinosModel extends ArsEntityModel<Alakarkinos> {
    public static Identifier MODEL = ArsNouveau.prefix("alakarkinos");
    public static Identifier TEXTURE = ArsNouveau.prefix("textures/entity/alakarkinos.png");
    public static Identifier ANIMATION = ArsNouveau.prefix("alakarkinos");


    @Override
    protected void capturePose(Alakarkinos animatable, GeoRenderState state, BonePose pose) {
        pose.hide("sea_bunny", animatable.getEntityData().get(Alakarkinos.HAS_HAT));
        pose.hide("hat", !animatable.getEntityData().get(Alakarkinos.HAS_HAT));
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
