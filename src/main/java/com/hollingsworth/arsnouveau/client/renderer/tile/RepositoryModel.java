package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.tile.RepositoryTile;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class RepositoryModel extends GeoModel<RepositoryTile> {

    public static final Identifier TEXTURE = ArsNouveau.prefix( "textures/block/repository.png");
    public static final Identifier MODEL = ArsNouveau.prefix( "repository");
    public static final Identifier ANIMATION = ArsNouveau.prefix( "empty");

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(RepositoryTile animatable) {
        return ANIMATION;
    }
}
