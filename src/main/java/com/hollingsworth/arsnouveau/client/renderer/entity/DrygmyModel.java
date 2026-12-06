package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.EntityDrygmy;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;


public class DrygmyModel<T extends LivingEntity & GeoAnimatable> extends ArsEntityModel<T> {

    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/drygmy.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "drygmy");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "drygmy_animations");

    @Override
    protected void capturePose(T entity, GeoRenderState state, BonePose pose) {
        if (entity instanceof EntityDrygmy wild) {
            state.addGeckolibData(TEXTURE_LOCATION, wild.getTexture());
        }
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return NORMAL_MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return state.getOrDefaultGeckolibData(TEXTURE_LOCATION, WILD_TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(T drygmy) {
        return ANIMATIONS;
    }
}