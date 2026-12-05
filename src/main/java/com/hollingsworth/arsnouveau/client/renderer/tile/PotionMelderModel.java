package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.tile.PotionMelderTile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class PotionMelderModel extends GeoModel<PotionMelderTile> {

    public static final Identifier model = ArsNouveau.prefix( "geo/potion_stirrer.geo.json");
    public static final Identifier texture = ArsNouveau.prefix( "textures/block/potion_stirrer.png");
    public static final Identifier anim = ArsNouveau.prefix( "animations/potion_melder_animation.json");

    @Override
    public Identifier getModelResource(PotionMelderTile volcanicTile) {
        return model;
    }

    @Override
    public Identifier getTextureResource(PotionMelderTile volcanicTile) {
        return texture;
    }

    @Override
    public Identifier getAnimationResource(PotionMelderTile volcanicTile) {
        return anim;
    }
}
