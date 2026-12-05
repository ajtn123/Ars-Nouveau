package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.tile.ScryersOculusTile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class ScryersEyeModel extends GeoModel<ScryersOculusTile> {
    public static Identifier SQUINTING = ArsNouveau.prefix( "textures/block/scryers_eye_squinting.png");
    public static Identifier IDLE = ArsNouveau.prefix( "textures/block/scryers_eye_idle.png");
    public static final Identifier anim = ArsNouveau.prefix( "animations/scryers_eye_animations.json");
    public static final Identifier model = ArsNouveau.prefix( "geo/scryers_eye.geo.json");

    @Override
    public Identifier getModelResource(ScryersOculusTile object) {
        return model;
    }

    @Override
    public Identifier getTextureResource(ScryersOculusTile object) {
        return object != null && object.playerNear ? SQUINTING : IDLE;
    }

    @Override
    public Identifier getAnimationResource(ScryersOculusTile animatable) {
        return anim;
    }
}
