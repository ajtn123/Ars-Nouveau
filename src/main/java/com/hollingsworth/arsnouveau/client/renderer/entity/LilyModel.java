package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.Lily;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;


public class LilyModel extends ArsEntityModel<Lily> {
    public static Identifier TEXTURE = ArsNouveau.prefix("textures/entity/lily.png");
    public static Identifier MODEL = ArsNouveau.prefix("lily");
    public static Identifier ANIMATION = ArsNouveau.prefix("lily_animations");
    @Override
    protected void capturePose(Lily entity, GeoRenderState state, BonePose pose) {
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.017453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.017453292F);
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
    public Identifier getAnimationResource(Lily whirlisprig) {
        return ANIMATION;
    }
}