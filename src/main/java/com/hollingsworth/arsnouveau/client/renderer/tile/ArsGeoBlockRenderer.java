package com.hollingsworth.arsnouveau.client.renderer.tile;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;

public abstract class ArsGeoBlockRenderer<T extends BlockEntity & GeoBlockEntity> extends GeoBlockRenderer<T, BlockEntityRenderState> {
    public ArsGeoBlockRenderer(BlockEntityRendererProvider.Context rendererProvider, GeoModel<T> modelProvider) {
        super(rendererProvider, modelProvider);
    }
}
