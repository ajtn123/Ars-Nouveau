package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.ToLongFunction;

/** A Source capability backed by the owning ME network. It keeps no local copy of the balance. */
final class NetworkSourceStorage extends AE2SourceStorage {
    private static final ThreadLocal<Set<IGrid>> VISITED_GRIDS = ThreadLocal.withInitial(
            () -> Collections.newSetFromMap(new IdentityHashMap<>()));
    private final IManagedGridNode node;
    private final IActionSource action;

    NetworkSourceStorage(IManagedGridNode node, IActionHost host) {
        this.node = node;
        action = IActionSource.ofMachine(host);
    }

    @Nullable IGrid grid() { return node.isActive() ? node.getGrid() : null; }

    @Override
    public Object storageIdentity() {
        IGrid grid = grid();
        return grid == null ? this : grid;
    }

    @Override
    public long getSourceLong() {
        return withNetwork(this::stored);
    }

    @Override
    public long getSourceCapacityLong() {
        return withNetwork(grid -> {
            long stored = stored(grid);
            return stored + Math.min(Long.MAX_VALUE - stored,
                    inventory(grid).insert(SourceKey.INSTANCE, Long.MAX_VALUE, Actionable.SIMULATE, action));
        });
    }

    @Override public long getMaxReceiveLong() { return Long.MAX_VALUE; }
    @Override public long getMaxExtractLong() { return Long.MAX_VALUE; }

    @Override
    public long receiveSource(long amount, boolean simulate) {
        return amount <= 0 ? 0 : withNetwork(grid -> StorageHelper.poweredInsert(grid.getEnergyService(), inventory(grid),
                SourceKey.INSTANCE, amount, action, simulate ? Actionable.SIMULATE : Actionable.MODULATE));
    }

    @Override
    public long extractSource(long amount, boolean simulate) {
        return amount <= 0 ? 0 : withNetwork(grid -> StorageHelper.poweredExtraction(grid.getEnergyService(), inventory(grid),
                SourceKey.INSTANCE, amount, action, simulate ? Actionable.SIMULATE : Actionable.MODULATE));
    }

    @Override
    public void setSource(long requested) {
        withNetwork(grid -> {
            long delta = Math.max(0, requested) - stored(grid);
            if (delta > 0) return inventory(grid).insert(SourceKey.INSTANCE, delta, Actionable.MODULATE, action);
            if (delta < 0) return inventory(grid).extract(SourceKey.INSTANCE, -delta, Actionable.MODULATE, action);
            return 0;
        });
    }

    @Override
    public long refundSource(long amount) {
        return amount <= 0 ? 0 : withNetwork(grid -> inventory(grid).insert(SourceKey.INSTANCE, amount, Actionable.MODULATE, action));
    }

    private long stored(IGrid grid) {
        return inventory(grid).extract(SourceKey.INSTANCE, Long.MAX_VALUE, Actionable.SIMULATE, action);
    }

    private long withNetwork(ToLongFunction<IGrid> operation) {
        IGrid grid = grid();
        if (grid == null) return 0;
        var visited = VISITED_GRIDS.get();
        if (!visited.add(grid)) return 0;
        try {
            return operation.applyAsLong(grid);
        } finally {
            visited.remove(grid);
            if (visited.isEmpty()) VISITED_GRIDS.remove();
        }
    }

    private static MEStorage inventory(IGrid grid) { return grid.getStorageService().getInventory(); }
}
