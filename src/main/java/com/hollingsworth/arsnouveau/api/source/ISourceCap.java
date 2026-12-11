package com.hollingsworth.arsnouveau.api.source;

public interface ISourceCap {


    boolean canAcceptSource(int source);

    boolean canProvideSource(int source);

    int getMaxExtract();

    int getMaxReceive();

    default boolean canExtract() {
        return canProvideSource(1);
    }

    default boolean canReceive() {
        return canAcceptSource(1);
    }

    /** Whether nearby consumers may discover this storage without an explicit Dominion Wand link. */
    default boolean allowsNearbyExtraction() {
        return true;
    }

    /** Whether nearby Sourcelinks and depositor relays may discover this storage automatically. */
    default boolean allowsNearbyInsertion() {
        return true;
    }

    /** Identity of the underlying storage, shared by proxies to the same contents. */
    default Object storageIdentity() {
        return this;
    }

    int getSource();

    int getSourceCapacity();

    default int getMaxSource() {
        return getSourceCapacity();
    }

    /**
     * Force set the amount of source stored, clamped to the max source.
     * Use for source generation or other use-cases without transfer rates.
     */
    void setSource(int source);

    void setMaxSource(int max);

    int receiveSource(final int source, boolean simulate);

    int extractSource(int source, boolean simulate);

    default long getSourceLong() {
        return getSource();
    }

    default long getSourceCapacityLong() {
        return getSourceCapacity();
    }

    default long getMaxReceiveLong() {
        return getMaxReceive();
    }

    default long getMaxExtractLong() {
        return getMaxExtract();
    }

    default void setSource(long source) {
        setSource(clampToInt(source));
    }

    default void setMaxSource(long capacity) {
        setMaxSource(clampToInt(capacity));
    }

    default long receiveSource(long source, boolean simulate) {
        return receiveSource(clampToInt(source), simulate);
    }

    default long extractSource(long source, boolean simulate) {
        return extractSource(clampToInt(source), simulate);
    }

    /** Restore a previously extracted amount. Capacity limits still apply, transfer limits do not. */
    default long refundSource(long amount) {
        if (amount <= 0) return 0;
        long starting = getSourceLong();
        setSource(starting + Math.min(amount, Long.MAX_VALUE - starting));
        return Math.max(0, getSourceLong() - starting);
    }

    static int clampToInt(long source) {
        return Math.clamp(source, 0, Integer.MAX_VALUE);
    }

}
