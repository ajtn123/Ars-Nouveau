package com.hollingsworth.arsnouveau.client.renderer.item;

import net.minecraft.world.item.Item;
import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;

@Deprecated(forRemoval = true)
public class FixedGeoItemRenderer<T extends Item & GeoItem> extends GeoItemRenderer<T> {
    public FixedGeoItemRenderer(GeoModel modelProvider) {
        super(modelProvider);
    }
}