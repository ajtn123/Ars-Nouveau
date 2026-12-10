package com.hollingsworth.arsnouveau.common.util;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.RemoteMenuChunkPacket;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicInteger;

@EventBusSubscriber(modid = ArsNouveau.MODID)
public final class RemoteMenuAccess {
    private static final AtomicInteger SNAPSHOT_SEQUENCE = new AtomicInteger();
    private static final ScopedValue<MenuView> VALIDATING = ScopedValue.newInstance();

    private RemoteMenuAccess() {}

    public interface Holder {
        @Nullable Target ars_nouveau$getRemoteTarget();
        void ars_nouveau$setRemoteTarget(@Nullable Target target);
    }

    public record Target(ServerLevel level, BlockPos pos, Block block, @Nullable BlockEntity blockEntity, int snapshot) {
        boolean isPresent(Player player) {
            return player.level() == level && level.isLoaded(pos) && level.getBlockState(pos).is(block)
                    && (blockEntity == null || level.getBlockEntity(pos) == blockEntity);
        }
    }

    private record MenuView(Player player, Vec3 position) {}

    public static void interact(ServerPlayer player, ServerLevel level, BlockPos position, Runnable useBlock) {
        if (player.level() != level || !level.isLoaded(position)) {
            return;
        }
        BlockPos pos = position.immutable();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        AbstractContainerMenu before = player.containerMenu;
        int snapshot = blockEntity != null ? shareChunk(player, level, pos) : 0;
        Target target = new Target(level, pos, level.getBlockState(pos).getBlock(), blockEntity, snapshot);
        boolean attached = false;
        try {
            useBlock.run();
            AbstractContainerMenu opened = player.containerMenu;
            if (opened != before && opened != player.inventoryMenu) {
                ((Holder) opened).ars_nouveau$setRemoteTarget(target);
                attached = true;
            }
        } finally {
            if (!attached) {
                releaseChunk(player, snapshot);
            }
        }
    }

    public static <M extends AbstractContainerMenu> boolean stillValid(M menu, Player player, Operation<Boolean> original) {
        Target target = ((Holder) menu).ars_nouveau$getRemoteTarget();
        if (target == null) {
            return original.call(menu, player);
        }
        return target.isPresent(player) && ScopedValue.where(VALIDATING, new MenuView(player, Vec3.atCenterOf(target.pos())))
                .call(() -> original.call(menu, player));
    }

    public static @Nullable Vec3 positionFor(Entity viewer) {
        if (!VALIDATING.isBound()) {
            return null;
        }
        MenuView view = VALIDATING.get();
        return view.player() == viewer ? view.position() : null;
    }

    @SubscribeEvent
    public static void menuClosed(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Holder holder = (Holder) event.getContainer();
            Target target = holder.ars_nouveau$getRemoteTarget();
            if (target != null) {
                holder.ars_nouveau$setRemoteTarget(null);
                releaseChunk(player, target.snapshot());
            }
        }
    }

    private static int shareChunk(ServerPlayer player, ServerLevel level, BlockPos pos) {
        ChunkPos chunkPos = ChunkPos.containing(pos);
        var chunkSource = level.getChunkSource();
        if (chunkSource.chunkMap.isChunkTracked(player, chunkPos.x(), chunkPos.z())) {
            return 0;
        }
        var chunk = chunkSource.getChunkNow(chunkPos.x(), chunkPos.z());
        if (chunk == null) {
            return 0;
        }
        int snapshot = SNAPSHOT_SEQUENCE.updateAndGet(previous -> previous == Integer.MAX_VALUE ? 1 : previous + 1);
        Networking.sendToPlayerClient(RemoteMenuChunkPacket.open(snapshot, chunk), player);
        return snapshot;
    }

    private static void releaseChunk(ServerPlayer player, int snapshot) {
        if (snapshot != 0 && player.connection.isAcceptingMessages()) {
            Networking.sendToPlayerClient(RemoteMenuChunkPacket.close(snapshot), player);
        }
    }
}
