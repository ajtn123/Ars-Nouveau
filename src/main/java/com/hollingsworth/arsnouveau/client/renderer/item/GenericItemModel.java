package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.common.items.AnimBlockItem;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class GenericItemModel extends GeoModel<AnimBlockItem> {
    GeoModel model;

    public GenericItemModel(GeoModel model) {
        this.model = model;
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return model.getModelResource(state);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return model.getTextureResource(state);
    }

    @Override
    public Identifier getAnimationResource(AnimBlockItem animBlockItem) {
        return model.getAnimationResource(null);
    }
}
