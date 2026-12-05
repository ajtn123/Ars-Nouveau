package com.hollingsworth.arsnouveau.client.renderer;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;

public class ANGeoModel<T extends GeoAnimatable> extends GeoModel<T> {
    public Identifier modelLocation;
    public Identifier textLoc;
    public Identifier animationLoc;
    public ANGeoModel(Identifier modelLocation, Identifier textLoc, Identifier animationLoc) {
        this.modelLocation = modelLocation;
        this.textLoc = textLoc;
        this.animationLoc = animationLoc;
    }

    public ANGeoModel(String modelLoc, String textLoc, String animationLoc) {
        this(ArsNouveau.prefix( modelLoc), ArsNouveau.prefix(textLoc), ArsNouveau.prefix( animationLoc));
    }

    @Override
    public Identifier getModelResource(T t) {
        return modelLocation;
    }

    @Override
    public Identifier getTextureResource(T t) {
        return textLoc;
    }

    @Override
    public Identifier getAnimationResource(T t) {
        return animationLoc;
    }
}
