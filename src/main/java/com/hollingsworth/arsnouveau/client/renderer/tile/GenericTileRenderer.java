package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.geckolib.renderer.GeoItemRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.geckolib.animatable.GeoAnimatable;

import java.util.function.Supplier;

public class GenericTileRenderer<T extends BlockEntity & GeoAnimatable> extends ArsGeoBlockRenderer<T> {


    public GenericTileRenderer(BlockEntityRendererProvider.Context rendererDispatcherIn, String loc) {
        super(rendererDispatcherIn, new GenericModel<>(loc));
    }

    public static Supplier<GeoItemRenderer<?>> getISTER(String loc) {
        return () -> new GenericItemBlockRenderer(new GenericModel<>(loc));
    }
}
