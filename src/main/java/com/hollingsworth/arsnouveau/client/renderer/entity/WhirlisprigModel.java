package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.Whirlisprig;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.constant.DataTickets;
import com.geckolib.animatable.GeoAnimatable;



public class WhirlisprigModel<T extends LivingEntity & GeoAnimatable> extends ArsEntityModel<T> {

    @Override
    protected void capturePose(T entity, GeoRenderState state, BonePose pose) {
        if (entity instanceof Whirlisprig wild) {
            state.addGeckolibData(TEXTURE_LOCATION, wild.getTexture());
        }
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.010453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.015453292F);
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "whirlisprig");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return state.getOrDefaultGeckolibData(TEXTURE_LOCATION, ArsNouveau.prefix( "textures/entity/whirlisprig.png"));
    }

    @Override
    public Identifier getAnimationResource(T whirlisprig) {
        return ArsNouveau.prefix( "whirlisprig_animations");
    }
}
