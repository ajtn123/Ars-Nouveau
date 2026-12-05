package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.model.GeoModel;

public class AmethystGolemModel<T extends LivingEntity & GeoEntity> extends GeoModel<T> {

    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/amethyst_golem.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "geo/amethyst_golem.geo.json");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "animations/amethyst_golem_animations.json");

    @Override
    public Identifier getModelResource(T drygmy) {
        return NORMAL_MODEL;
    }

    @Override
    public Identifier getTextureResource(T drygmy) {
        return WILD_TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(T drygmy) {
        return ANIMATIONS;
    }

}
