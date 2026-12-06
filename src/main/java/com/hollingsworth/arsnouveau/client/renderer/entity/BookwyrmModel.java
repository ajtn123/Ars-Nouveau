package com.hollingsworth.arsnouveau.client.renderer.entity;// Made with Blockbench 3.6.6

import com.hollingsworth.arsnouveau.common.entity.EntityBookwyrm;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;


public class BookwyrmModel<T extends LivingEntity & GeoAnimatable> extends ArsEntityModel<T> {

    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/book_wyrm_blue.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "book_wyrm");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "book_wyrm_animation");

    @Override
    protected void capturePose(T entity, GeoRenderState state, BonePose pose) {
        if (entity instanceof EntityBookwyrm bookwyrm) {
            state.addGeckolibData(TEXTURE_LOCATION, bookwyrm.getTexture());
        }
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.010453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.015453292F);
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
    public Identifier getAnimationResource(T wyrm) {
        return ANIMATIONS;
    }
}