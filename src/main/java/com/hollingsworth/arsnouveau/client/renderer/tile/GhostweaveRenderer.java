package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.tile.GhostWeaveTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GhostweaveRenderer extends MimicBlockRenderer<GhostWeaveTile> {
    public GhostweaveRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected @Nullable BlockState displayState(GhostWeaveTile tile, boolean magicFind) {
        return magicFind || !tile.isInvisible() ? tile.mimicState : null;
    }
}
