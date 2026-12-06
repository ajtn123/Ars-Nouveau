package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.tile.ItemDetectorTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

public class ItemDetectorRenderer extends DisplayedItemRenderer<ItemDetectorTile> {
    public ItemDetectorRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 2);
    }

    @Override
    protected ItemStack displayStack(ItemDetectorTile tile) {
        return tile.filterStack;
    }

}
