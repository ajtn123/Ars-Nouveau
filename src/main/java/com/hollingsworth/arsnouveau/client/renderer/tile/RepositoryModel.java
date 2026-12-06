package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.tile.RepositoryTile;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.model.GeoModel;

public class RepositoryModel extends GeoModel<RepositoryTile> {

    public static final Identifier TEXTURE = ArsNouveau.prefix( "textures/block/repository.png");
    public static final Identifier MODEL = ArsNouveau.prefix( "repository");
    public static final Identifier ANIMATION = ArsNouveau.prefix( "empty");

    public RepositoryModel(){
    }

    @Override
    public void setCustomAnimations(RepositoryTile repo, long instanceId, AnimationTest<RepositoryTile> animationState) {
        super.setCustomAnimations(repo, instanceId, animationState);
        int level = repo.fillLevel;
        String[] configuration = repo.configuration > RepositoryTile.CONFIGURATIONS.length ? RepositoryTile.CONFIGURATIONS[0] : RepositoryTile.CONFIGURATIONS[repo.configuration];
        this.getBone(configuration[0]).get().setHidden(level == 0);
        this.getBone(configuration[1]).get().setHidden(level < 3);
        this.getBone(configuration[2]).get().setHidden(level < 5);
        this.getBone(configuration[3]).get().setHidden(level < 7);
        this.getBone(configuration[4]).get().setHidden(level < 9);
        this.getBone(configuration[5]).get().setHidden(level < 11);
        this.getBone(configuration[6]).get().setHidden(level < 12);
        this.getBone(configuration[7]).get().setHidden(level < 13);
        this.getBone(configuration[8]).get().setHidden(level < 14);
        this.getBone(configuration[9]).get().setHidden(level < 15);
    }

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
