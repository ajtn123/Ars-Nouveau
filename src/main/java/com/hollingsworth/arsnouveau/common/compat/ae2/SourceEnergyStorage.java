package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IEnergyService;
import org.jetbrains.annotations.Nullable;

final class SourceEnergyStorage extends AE2SourceStorage {
    private final IManagedGridNode node;

    SourceEnergyStorage(IManagedGridNode node) {
        this.node = node;
    }

    private @Nullable IEnergyService energy() {
        var grid = node.getGrid();
        return grid == null ? null : grid.getEnergyService();
    }

    @Override public long getSourceLong() { return 0; }
    @Override public long getSourceCapacityLong() { return getMaxReceiveLong(); }
    @Override public long getMaxExtractLong() { return 0; }
    @Override public boolean allowsNearbyExtraction() { return false; }
    @Override public void setSource(long amount) {}
    @Override public long extractSource(long amount, boolean simulate) { return 0; }

    @Override
    public long getMaxReceiveLong() {
        var energy = energy();
        return energy == null ? 0 : (long) (energy.getMaxStoredPower() / ArsAE2.AE_PER_SOURCE.get());
    }

    @Override
    public long receiveSource(long amount, boolean simulate) {
        var energy = energy();
        if (energy == null || amount <= 0) return 0;
        double rate = ArsAE2.AE_PER_SOURCE.get();
        double offered = amount * rate;
        long accepted = Math.clamp((long) Math.floor((offered - energy.injectPower(offered, Actionable.SIMULATE)) / rate), 0, amount);
        if (simulate || accepted == 0) return accepted;
        double left = energy.injectPower(accepted * rate, Actionable.MODULATE);
        return Math.max(0, accepted - (long) Math.ceil(left / rate));
    }
}
