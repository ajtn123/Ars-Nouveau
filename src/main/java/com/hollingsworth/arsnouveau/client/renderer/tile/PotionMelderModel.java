package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.tile.PotionMelderTile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class PotionMelderModel extends GeoModel<PotionMelderTile> {

    public static final Identifier model = ArsNouveau.prefix( "potion_stirrer");
    public static final Identifier texture = ArsNouveau.prefix( "textures/block/potion_stirrer.png");
    public static final Identifier anim = ArsNouveau.prefix( "potion_melder_animation");

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return model;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return texture;
    }

    @Override
    public Identifier getAnimationResource(PotionMelderTile volcanicTile) {
        return anim;
    }
}
