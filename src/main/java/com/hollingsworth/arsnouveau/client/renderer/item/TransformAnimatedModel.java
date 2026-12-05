package com.hollingsworth.arsnouveau.client.renderer.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;

import javax.annotation.Nullable;

public abstract class TransformAnimatedModel<T extends GeoAnimatable> extends GeoModel<T> {


    public Identifier getModelResource(T object) {
        return getModelResource(object, null);
    }


    public abstract Identifier getModelResource(T object, @Nullable ItemDisplayContext transformType);

}
