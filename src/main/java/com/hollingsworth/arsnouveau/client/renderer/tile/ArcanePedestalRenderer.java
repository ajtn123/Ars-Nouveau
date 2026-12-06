package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.tile.ArcanePedestalTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class ArcanePedestalRenderer extends DisplayedItemRenderer<ArcanePedestalTile> {
    public ArcanePedestalRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 3);
    }

    @Override
    protected ItemStack displayStack(ArcanePedestalTile tile) {
        return tile.getStack();
    }

    @Override
    protected Vec3 offset(ArcanePedestalTile tile) {
        var state = tile.getBlockState();
        if (!state.hasProperty(BlockStateProperties.FACING)) {
            return new Vec3(0.5, 1.1, 0.5);
        }
        return switch (state.getValue(BlockStateProperties.FACING)) {
            case DOWN -> new Vec3(0.5, 0.4, 0.5);
            case WEST -> new Vec3(0.45, 0.5, 0.5);
            case EAST -> new Vec3(0.55, 0.5, 0.5);
            case SOUTH -> new Vec3(0.5, 0.5, 0.55);
            case NORTH -> new Vec3(0.5, 0.5, 0.45);
            case UP -> new Vec3(0.5, 0.6, 0.5);
        };
    }
}
