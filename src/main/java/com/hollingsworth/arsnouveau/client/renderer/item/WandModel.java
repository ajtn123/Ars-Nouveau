package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.Wand;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class WandModel extends GeoModel<Wand> {

    @Override
    public Identifier getModelResource(Wand wand) {
        return ArsNouveau.prefix( "geo/wand.geo.json");
    }

    @Override
    public Identifier getTextureResource(Wand wand) {
        return ArsNouveau.prefix( "textures/item/wand.png");
    }

    @Override
    public Identifier getAnimationResource(Wand wand) {
        return ArsNouveau.prefix( "animations/wand_animation.json");
    }
}
