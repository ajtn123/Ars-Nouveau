package com.hollingsworth.arsnouveau.common.network;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.util.RemoteMenuChunkStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

public final class RemoteMenuChunkPacket extends AbstractPacket {
    public static final Type<RemoteMenuChunkPacket> TYPE = new Type<>(ArsNouveau.prefix("remote_menu_chunk"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RemoteMenuChunkPacket> CODEC =
            StreamCodec.ofMember(RemoteMenuChunkPacket::toBytes, RemoteMenuChunkPacket::new);

    private final int snapshot;
    private final @Nullable ChunkPos pos;
    private final @Nullable ClientboundLevelChunkPacketData data;

    private RemoteMenuChunkPacket(int snapshot, @Nullable ChunkPos pos, @Nullable ClientboundLevelChunkPacketData data) {
        this.snapshot = snapshot;
        this.pos = pos;
        this.data = data;
    }

    private RemoteMenuChunkPacket(RegistryFriendlyByteBuf buffer) {
        snapshot = buffer.readVarInt();
        pos = buffer.readBoolean() ? buffer.readChunkPos() : null;
        data = pos == null ? null : new ClientboundLevelChunkPacketData(buffer, pos.x(), pos.z());
    }

    public static RemoteMenuChunkPacket open(int snapshot, LevelChunk chunk) {
        return new RemoteMenuChunkPacket(snapshot, chunk.getPos(), new ClientboundLevelChunkPacketData(chunk));
    }

    public static RemoteMenuChunkPacket close(int snapshot) {
        return new RemoteMenuChunkPacket(snapshot, null, null);
    }

    @Override
    void toBytes(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(snapshot);
        buffer.writeBoolean(pos != null);
        if (pos != null && data != null) {
            buffer.writeChunkPos(pos);
            data.write(buffer);
        }
    }

    @Override
    public void onClientReceived(Minecraft minecraft, Player player) {
        if (minecraft.level == null) {
            return;
        }
        var storage = (RemoteMenuChunkStorage) minecraft.level.getChunkSource();
        if (pos != null && data != null) {
            storage.ars_nouveau$storeRemoteChunk(snapshot, pos, data);
        } else {
            storage.ars_nouveau$releaseRemoteChunk(snapshot);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
