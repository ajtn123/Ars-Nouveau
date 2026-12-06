package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.Wand;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderState;

public class WandModel extends GeoModel<Wand> {

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "wand");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return ArsNouveau.prefix( "textures/item/wand.png");
    }

    @Override
    public Identifier getAnimationResource(Wand wand) {
        return ArsNouveau.prefix( "wand_animation");
    }
}
