package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.tile.ScryersOculusTile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class ScryersEyeModel extends GeoModel<ScryersOculusTile> {
    public static Identifier SQUINTING = ArsNouveau.prefix( "textures/block/scryers_eye_squinting.png");
    public static Identifier IDLE = ArsNouveau.prefix( "textures/block/scryers_eye_idle.png");
    public static final Identifier anim = ArsNouveau.prefix( "scryers_eye_animations");
    public static final Identifier model = ArsNouveau.prefix( "scryers_eye");

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return model;
    }

    private static final DataTicket<Boolean> SQUINT = DataTicket.create("ars_nouveau:oculus_squint", Boolean.class);

    @Override
    public void addAdditionalStateData(ScryersOculusTile tile, Object related, GeoRenderState state) {
        state.addGeckolibData(SQUINT, tile.playerNear);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return state.getOrDefaultGeckolibData(SQUINT, false) ? SQUINTING : IDLE;
    }

    @Override
    public Identifier getAnimationResource(ScryersOculusTile animatable) {
        return anim;
    }
}
