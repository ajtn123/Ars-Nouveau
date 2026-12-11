package com.hollingsworth.arsnouveau.common.compat.ae2;

import com.hollingsworth.arsnouveau.api.source.ISourceCap;

/** Keep AE2 quantities in the long API, including simulations used by Ars relays. */
abstract class AE2SourceStorage implements ISourceCap {
    @Override public final int getSource() { return ISourceCap.clampToInt(getSourceLong()); }
    @Override public final int getSourceCapacity() { return ISourceCap.clampToInt(getSourceCapacityLong()); }
    @Override public final int getMaxReceive() { return ISourceCap.clampToInt(getMaxReceiveLong()); }
    @Override public final int getMaxExtract() { return ISourceCap.clampToInt(getMaxExtractLong()); }
    @Override public final void setSource(int amount) { setSource((long) amount); }
    @Override public final void setMaxSource(int ignored) {}
    @Override public final int receiveSource(int amount, boolean simulate) { return (int) receiveSource((long) amount, simulate); }
    @Override public final int extractSource(int amount, boolean simulate) { return (int) extractSource((long) amount, simulate); }
    @Override public final boolean canAcceptSource(int amount) { return amount > 0 && receiveSource((long) amount, true) > 0; }
    @Override public final boolean canProvideSource(int amount) { return amount > 0 && extractSource((long) amount, true) > 0; }

    @Override public abstract long getSourceLong();
    @Override public abstract long getSourceCapacityLong();
    @Override public abstract long getMaxReceiveLong();
    @Override public abstract long getMaxExtractLong();
    @Override public abstract void setSource(long amount);
    @Override public abstract long receiveSource(long amount, boolean simulate);
    @Override public abstract long extractSource(long amount, boolean simulate);
}
