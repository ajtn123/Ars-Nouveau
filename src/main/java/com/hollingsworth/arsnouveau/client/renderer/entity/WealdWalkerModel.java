package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WealdWalker;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.geckolib.constant.DataTickets;


public class WealdWalkerModel<W extends WealdWalker> extends ArsEntityModel<W> {
    String type;

    public WealdWalkerModel(String type) {
        super();
        this.type = type;
    }

    @Override
    protected void capturePose(W entity, GeoRenderState state, BonePose pose) {
        state.addGeckolibData(MODEL_LOCATION, ArsNouveau.prefix(type + (entity.isBaby() ? "_waddler" : "_walker")));
        state.addGeckolibData(TEXTURE_LOCATION, ArsNouveau.prefix("textures/entity/" + type + (entity.isBaby() ? "_waddler.png" : "_walker.png")));
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.010453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.015453292F);
        if (entity.getEntityData().get(WealdWalker.CASTING)) {
            pose.rotateX("leg_right", Mth.cos(entity.walkAnimation.position() * 0.6662F) * 1.4F * entity.walkAnimation.speed());
            pose.rotateX("leg_left", Mth.cos(entity.walkAnimation.position() * 0.6662F + (float) Math.PI) * 1.4F * entity.walkAnimation.speed());
        }
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return state.getGeckolibData(MODEL_LOCATION);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return state.getGeckolibData(TEXTURE_LOCATION);
    }

    @Override
    public Identifier getAnimationResource(WealdWalker walker) {
        return walker.isBaby() ? ArsNouveau.prefix( "weald_waddler_animations") : ArsNouveau.prefix( "weald_walker_animations");
    }
}
