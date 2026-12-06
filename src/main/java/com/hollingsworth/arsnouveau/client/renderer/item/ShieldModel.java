package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.EnchantersShield;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class ShieldModel extends GeoModel<EnchantersShield> {

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "shield");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return ArsNouveau.prefix( "textures/item/enchanters_shield.png");
    }

    @Override
    public Identifier getAnimationResource(EnchantersShield wand) {
        return ArsNouveau.prefix( "shield");
    }
}
