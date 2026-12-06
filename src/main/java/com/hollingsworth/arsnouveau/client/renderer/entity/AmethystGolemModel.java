package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.model.GeoModel;

public class AmethystGolemModel<T extends LivingEntity & GeoEntity> extends GeoModel<T> {

    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/amethyst_golem.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "amethyst_golem");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "amethyst_golem_animations");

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
