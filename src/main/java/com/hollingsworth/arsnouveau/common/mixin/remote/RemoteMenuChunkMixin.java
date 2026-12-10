package com.hollingsworth.arsnouveau.common.mixin.remote;

import com.hollingsworth.arsnouveau.common.util.RemoteMenuChunkStorage;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ClientChunkCache.class)
public abstract class RemoteMenuChunkMixin implements RemoteMenuChunkStorage {
    @Shadow @Final private ClientLevel level;

    @Unique private volatile List<RemoteSnapshot> ars_nouveau$snapshots = List.of();

    @Override
    public void ars_nouveau$storeRemoteChunk(int snapshot, ChunkPos pos, ClientboundLevelChunkPacketData data) {
        LevelChunk chunk = new LevelChunk(level, pos);
        chunk.replaceWithPacketData(data.getReadBuffer(), data.getHeightmaps(), data.getBlockEntitiesTagsConsumer(pos.x(), pos.z()));
        var next = new ArrayList<>(ars_nouveau$snapshots);
        next.addFirst(new RemoteSnapshot(snapshot, chunk));
        ars_nouveau$snapshots = List.copyOf(next);
    }

    @Override
    public void ars_nouveau$releaseRemoteChunk(int snapshot) {
        for (RemoteSnapshot candidate : ars_nouveau$snapshots) {
            if (candidate.id() == snapshot) {
                ars_nouveau$snapshots = ars_nouveau$snapshots.stream().filter(other -> other != candidate).toList();
                candidate.chunk().clearAllBlockEntities();
                return;
            }
        }
    }

    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/LevelChunk;",
            at = @At("RETURN"), cancellable = true)
    private void ars_nouveau$menuChunk(int x, int z, ChunkStatus status, boolean load, CallbackInfoReturnable<LevelChunk> callback) {
        LevelChunk normal = callback.getReturnValue();
        if (normal == null || normal instanceof EmptyLevelChunk) {
            for (RemoteSnapshot candidate : ars_nouveau$snapshots) {
                LevelChunk chunk = candidate.chunk();
                if (chunk.getPos().x() == x && chunk.getPos().z() == z) {
                    callback.setReturnValue(chunk);
                    return;
                }
            }
        }
    }

    public record RemoteSnapshot(int id, LevelChunk chunk) {}
}
