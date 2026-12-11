package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import com.hollingsworth.arsnouveau.api.source.ISourceCap;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

record SourceBuses(ServerLevel level, BlockPos target, Direction face)
        implements StackImportStrategy, StackExportStrategy, ExternalStorageStrategy {
    private @Nullable ISourceCap findStorage() {
        return level.isLoaded(target) ? level.getCapability(CapabilityRegistry.SOURCE_CAPABILITY, target, face) : null;
    }

    private @Nullable IGrid callerGrid() {
        var bus = GridHelper.getNodeHost(level, target.relative(face));
        var node = bus == null ? null : bus.getGridNode(face.getOpposite());
        return node == null ? null : node.getGrid();
    }

    private boolean ownGrid(ISourceCap capability) {
        return capability instanceof NetworkSourceStorage network && network.grid() != null && network.grid() == callerGrid();
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        var source = findStorage();
        if (source == null || ownGrid(source) || !context.isKeyTypeEnabled(SourceKey.TYPE)) return false;
        var filter = context.getFilter();
        if (!filter.isEmpty() && filter.isListed(SourceKey.INSTANCE) == context.isInverted()) return false;
        long amountPerOp = SourceKey.TYPE.getAmountPerOperation();
        long available = source.extractSource(context.getOperationsRemaining() * amountPerOp, true);
        if (available <= 0) return false;
        var inventory = context.getInternalStorage().getInventory();
        var action = context.getActionSource();
        long capacity = inventory.insert(SourceKey.INSTANCE, available, Actionable.SIMULATE, action);
        if (capacity <= 0) return false;
        long extracted = source.extractSource(capacity, false);
        if (extracted <= 0) return false;
        long inserted = inventory.insert(SourceKey.INSTANCE, extracted, Actionable.MODULATE, action);
        if (inserted < extracted) source.refundSource(extracted - inserted);
        if (inserted > 0) context.reduceOperationsRemaining(Math.ceilDiv(inserted, amountPerOp));
        return inserted > 0;
    }

    @Override
    public long transfer(StackTransferContext context, AEKey key, long amount) {
        var dest = findStorage();
        if (key != SourceKey.INSTANCE || amount <= 0 || dest == null || ownGrid(dest)) return 0;
        long capacity = dest.receiveSource(amount, true);
        if (capacity <= 0) return 0;
        var inventory = context.getInternalStorage().getInventory();
        var action = context.getActionSource();
        long extracted = StorageHelper.poweredExtraction(context.getEnergySource(), inventory, key, capacity, action);
        if (extracted <= 0) return 0;
        long inserted = dest.receiveSource(extracted, false);
        if (inserted < extracted) inventory.insert(key, extracted - inserted, Actionable.MODULATE, action);
        return inserted;
    }

    @Override
    public long push(AEKey key, long amount, Actionable mode) {
        var dest = findStorage();
        return key == SourceKey.INSTANCE && amount > 0 && dest != null && !ownGrid(dest)
                ? dest.receiveSource(amount, mode == Actionable.SIMULATE) : 0;
    }

    @Override
    public @Nullable MEStorage createWrapper(boolean extractableOnly, Runnable onChange) {
        var storage = findStorage();
        if (storage == null || ownGrid(storage)) return null;
        return new MEStorage() {
            @Override
            public long insert(AEKey key, long amount, Actionable mode, IActionSource action) {
                return pushAndNotify(key, amount, mode, onChange);
            }

            @Override
            public long extract(AEKey key, long amount, Actionable mode, IActionSource action) {
                var source = findStorage();
                if (key != SourceKey.INSTANCE || amount <= 0 || source == null || ownGrid(source)) return 0;
                long extracted = source.extractSource(amount, mode == Actionable.SIMULATE);
                if (extracted > 0 && mode == Actionable.MODULATE) onChange.run();
                return extracted;
            }

            @Override
            public void getAvailableStacks(KeyCounter out) {
                var source = findStorage();
                if (source == null || ownGrid(source)) return;
                long amount = source.getSourceLong();
                if (extractableOnly && source.extractSource(1L, true) == 0) return;
                if (amount > 0) out.add(SourceKey.INSTANCE, amount);
            }

            @Override public Component getDescription() { return SourceKey.NAME; }
        };
    }

    private long pushAndNotify(AEKey key, long amount, Actionable mode, Runnable onChange) {
        long inserted = push(key, amount, mode);
        if (inserted > 0 && mode == Actionable.MODULATE) onChange.run();
        return inserted;
    }
}
