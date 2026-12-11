package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;

final class InterfaceSourceStorage extends AE2SourceStorage {
    private final GenericInternalInventory inventory;

    InterfaceSourceStorage(GenericInternalInventory inventory) {
        this.inventory = inventory;
    }

    @Override public boolean allowsNearbyInsertion() { return false; }
    @Override public Object storageIdentity() { return inventory; }
    @Override public long getSourceCapacityLong() { return getSourceLong() + receiveSource(Long.MAX_VALUE, true); }
    @Override public long getMaxReceiveLong() { return getSourceCapacityLong(); }
    @Override public long getMaxExtractLong() { return getSourceLong(); }

    @Override
    public long getSourceLong() {
        long amount = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (inventory.getKey(slot) == SourceKey.INSTANCE) amount += inventory.getAmount(slot);
        }
        return amount;
    }

    @Override
    public void setSource(long amount) {
        long delta = Math.max(0, amount) - getSourceLong();
        if (delta < 0) extractSource(-delta, false);
        else receiveSource(delta, false);
    }

    @Override
    public long receiveSource(long amount, boolean simulate) {
        if (!inventory.canInsert() || amount <= 0) return 0;
        return move(amount, simulate, true);
    }

    @Override
    public long extractSource(long amount, boolean simulate) {
        if (!inventory.canExtract() || amount <= 0) return 0;
        return move(amount, simulate, false);
    }

    private long move(long amount, boolean simulate, boolean insert) {
        var mode = simulate ? Actionable.SIMULATE : Actionable.MODULATE;
        long remaining = amount;
        for (int slot = 0; slot < inventory.size() && remaining > 0; slot++) {
            remaining -= insert ? inventory.insert(slot, SourceKey.INSTANCE, remaining, mode)
                    : inventory.extract(slot, SourceKey.INSTANCE, remaining, mode);
        }
        return amount - remaining;
    }

    @Override
    public long refundSource(long amount) {
        return receiveSource(amount, false);
    }
}
