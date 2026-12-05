package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.EntityChimeraProjectile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class ChimeraProjectileModel extends GeoModel<EntityChimeraProjectile> {

    private static final Identifier TEXTURE = ArsNouveau.prefix( "textures/entity/spike.png");

    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "geo/spike.geo.json");

    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "animations/spike_animations.json");

    @Override
    public Identifier getModelResource(EntityChimeraProjectile object) {
        return NORMAL_MODEL;
    }

    @Override
    public Identifier getTextureResource(EntityChimeraProjectile object) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(EntityChimeraProjectile animatable) {
        return ANIMATIONS;
    }
}
