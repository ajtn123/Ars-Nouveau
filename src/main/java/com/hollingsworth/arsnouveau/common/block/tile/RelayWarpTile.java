package com.hollingsworth.arsnouveau.common.block.tile;

import com.hollingsworth.arsnouveau.api.source.ISourceCap;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RelayWarpTile extends RelaySplitterTile {

    public RelayWarpTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public RelayWarpTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.RELAY_WARP_TILE.get(), pos, state);
    }

    @Override
    public void createParticles(BlockPos from, BlockPos to) {
        if (level.getBlockEntity(to) instanceof RelayWarpTile) {
            ParticleUtil.spawnTouchPacket(level, getBlockPos(), new ParticleColor(220, 50, 220));
            ParticleUtil.spawnTouchPacket(level, to, new ParticleColor(220, 50, 220));
        } else {
            super.createParticles(from, to);
        }
    }

    /** Each block beyond the range of other relays adds 1% to the chance that 30% of the source is lost. */
    @Override
    protected int sendSource(BlockPos toPos, ISourceCap target, int amount) {
        int sent = super.sendSource(toPos, target, amount);
        if (sent == 0 || !(level.getBlockEntity(toPos) instanceof RelayWarpTile)) {
            return sent;
        }
        double lossChance = (BlockUtil.distanceFrom(toPos, worldPosition) - getMaxDistance()) / 100;
        if (level.getRandom().nextFloat() >= lossChance) {
            return sent;
        }
        int arrived = Math.max(1, sent * 7 / 10);
        target.extractSource(sent - arrived, false);
        return arrived;
    }

    @Override
    public boolean closeEnough(BlockPos pos) {
        return level.getBlockEntity(pos) instanceof RelayWarpTile || super.closeEnough(pos);
    }
}
