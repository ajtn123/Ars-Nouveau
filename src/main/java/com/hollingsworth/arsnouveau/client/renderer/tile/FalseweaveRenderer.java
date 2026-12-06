package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.tile.FalseWeaveTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FalseweaveRenderer extends MimicBlockRenderer<FalseWeaveTile> {
    public FalseweaveRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected @Nullable BlockState displayState(FalseWeaveTile tile, boolean magicFind) {
        return magicFind ? null : tile.mimicState;
    }
}
