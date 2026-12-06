package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.EntityChimeraProjectile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class ChimeraProjectileModel extends GeoModel<EntityChimeraProjectile> {

    private static final Identifier TEXTURE = ArsNouveau.prefix( "textures/entity/spike.png");

    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "spike");

    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "spike_animations");

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return NORMAL_MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(EntityChimeraProjectile animatable) {
        return ANIMATIONS;
    }
}
