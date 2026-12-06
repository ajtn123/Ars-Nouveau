package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.Nook;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.geckolib.constant.DataTickets;


public class NookModel extends ArsEntityModel<Nook> {

    public static Identifier TEXTURE = ArsNouveau.prefix("textures/entity/nook.png");
    public static Identifier MODEL = ArsNouveau.prefix("nook");
    public static Identifier ANIMATION = ArsNouveau.prefix("nook_animation");

    @Override
    protected void capturePose(Nook entity, GeoRenderState state, BonePose pose) {
        if(entity.isOrderedToSit()) {
            pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F - 32.5f * ((float) Math.PI / 180f));
            pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.010453292F);
        }else{
            pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * ((float) Math.PI / 180f));
            pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * ((float) Math.PI / 180f));
        }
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
    public Identifier getAnimationResource(Nook nook) {
        return ANIMATION;
    }
}
