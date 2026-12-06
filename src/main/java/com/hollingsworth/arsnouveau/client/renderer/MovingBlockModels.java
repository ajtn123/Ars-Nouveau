package com.hollingsworth.arsnouveau.client.renderer;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class MovingBlockModels {
    private MovingBlockModels() {}

    public static MovingBlockRenderState capture(Level level, BlockPos position, BlockPos seedPosition, BlockState block) {
        var state = new MovingBlockRenderState();
        state.blockPos = position;
        state.randomSeedPos = seedPosition;
        state.blockState = block;
        if (level instanceof ClientLevel client) {
            state.biome = client.getBiome(position);
            state.cardinalLighting = client.cardinalLighting();
            state.lightEngine = client.getLightEngine();
            state.modelData = client.getModelData(position);
        }
        return state;
    }
}
