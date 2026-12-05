package com.hollingsworth.arsnouveau.common.block;

import com.hollingsworth.arsnouveau.common.block.tile.RelayWarpTile;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RelayWarpBlock extends Relay {

    public RelayWarpBlock(Properties properties, String registry) {
        super(properties);
    }

    public RelayWarpBlock(ResourceKey<Block> id) {
        super(id);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RelayWarpTile(pos, state);
    }
}
