package com.hollingsworth.arsnouveau.common.util;

import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.ChunkPos;

public interface RemoteMenuChunkStorage {
    void ars_nouveau$storeRemoteChunk(int snapshot, ChunkPos pos, ClientboundLevelChunkPacketData data);
    void ars_nouveau$releaseRemoteChunk(int snapshot);
}
