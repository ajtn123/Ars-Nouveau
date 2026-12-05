package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.resources.Identifier;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;


public class GenericModel<T extends GeoAnimatable> extends GeoModel<T> {
    public String path;

    public Identifier modelLocation;
    public Identifier textLoc;
    public Identifier animationLoc;
    public String textPathRoot = "block";
    public String name;

    public GenericModel(String name) {
        this.modelLocation = ArsNouveau.prefix( "geo/" + name + ".geo.json");
        this.textLoc = ArsNouveau.prefix( "textures/" + textPathRoot + "/" + name + ".png");
        this.animationLoc = ArsNouveau.prefix( "animations/" + name + "_animations.json");
        this.name = name;
    }

    public GenericModel(String name, String textPath) {
        this(name);
        this.textPathRoot = textPath;
        this.textLoc = ArsNouveau.prefix( "textures/" + textPathRoot + "/" + name + ".png");
    }

    public GenericModel withEmptyAnim(){
        this.animationLoc = ArsNouveau.prefix( "animations/empty.json");
        return this;
    }

    @Override
    public Identifier getModelResource(T GeoAnimatable) {
        return modelLocation;
    }

    @Override
    public Identifier getTextureResource(T GeoAnimatable) {
        return textLoc;
    }

    @Override
    public Identifier getAnimationResource(T GeoAnimatable) {
        return animationLoc;
    }
}