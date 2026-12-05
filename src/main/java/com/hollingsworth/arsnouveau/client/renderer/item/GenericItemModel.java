package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.common.items.AnimBlockItem;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class GenericItemModel extends GeoModel<AnimBlockItem> {
    GeoModel model;

    public GenericItemModel(GeoModel model) {
        this.model = model;
    }

    @Override
    public Identifier getModelResource(AnimBlockItem animBlockItem) {
        return model.getModelResource(null);
    }

    @Override
    public Identifier getTextureResource(AnimBlockItem animBlockItem) {
        return model.getTextureResource(null);
    }

    @Override
    public Identifier getAnimationResource(AnimBlockItem animBlockItem) {
        return model.getAnimationResource(null);
    }
}
