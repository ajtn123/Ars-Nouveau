package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.common.block.tile.MirrorWeaveTile;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MirrorweaveRenderer extends MimicBlockRenderer<MirrorWeaveTile> {
    public MirrorweaveRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected @Nullable BlockState displayState(MirrorWeaveTile tile, boolean magicFind) {
        return magicFind ? BlockRegistry.MIRROR_WEAVE.defaultBlockState() : tile.mimicState;
    }
}
