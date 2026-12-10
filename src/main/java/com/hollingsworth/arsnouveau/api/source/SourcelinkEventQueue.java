package com.hollingsworth.arsnouveau.api.source;

import com.hollingsworth.arsnouveau.common.block.tile.SourcelinkTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.Event;

public final class SourcelinkEventQueue {
    public static final int EVENT_RANGE = 15;

    private SourcelinkEventQueue() {
    }

    public static void addManaEvent(Level level, Class<? extends SourcelinkTile> tileType, int amount, Event event, BlockPos sourcePos) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }

        int minChunkX = SectionPos.blockToSectionCoord(sourcePos.getX() - EVENT_RANGE);
        int maxChunkX = SectionPos.blockToSectionCoord(sourcePos.getX() + EVENT_RANGE);
        int minChunkZ = SectionPos.blockToSectionCoord(sourcePos.getZ() - EVENT_RANGE);
        int maxChunkZ = SectionPos.blockToSectionCoord(sourcePos.getZ() + EVENT_RANGE);
        double closestDistance = EVENT_RANGE * EVENT_RANGE;
        SourcelinkTile closest = null;

        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int z = minChunkZ; z <= maxChunkZ; z++) {
                LevelChunk chunk = server.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (var blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity.getClass() != tileType || blockEntity.isRemoved()) {
                        continue;
                    }
                    SourcelinkTile link = tileType.cast(blockEntity);
                    double distance = sourcePos.distSqr(link.getBlockPos());
                    if (distance > closestDistance || !link.eventInRange(sourcePos, event) || !link.canAcceptSource()) {
                        continue;
                    }
                    if (closest == null || distance < closestDistance || link.getBlockPos().compareTo(closest.getBlockPos()) < 0) {
                        closest = link;
                        closestDistance = distance;
                    }
                }
            }
        }
        if (closest != null) {
            closest.getManaEvent(sourcePos, amount);
        }
    }
}
