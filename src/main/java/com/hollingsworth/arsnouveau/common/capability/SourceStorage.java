package com.hollingsworth.arsnouveau.common.capability;

import com.hollingsworth.arsnouveau.api.source.ISourceCap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

public class SourceStorage implements ISourceCap, ValueIOSerializable {
    public static final String SOURCE_TAG = "source";
    protected long source;
    protected long capacity;
    protected long maxReceive;
    protected long maxExtract;

    /**
     * Constructor for creating a new empty source storage, with maximum transfer rate.
     *
     * @param capacity The maximum amount of source that can be stored.
     */
    public SourceStorage(long capacity) {
        this(capacity, capacity, capacity, 0);
    }

    /**
     * Constructor for creating a new empty source storage, with specific transfer rates.
     *
     * @param capacity    The maximum amount of source that can be stored.
     * @param maxTransfer The maximum amount of source that can be transferred per operation.
     */
    public SourceStorage(long capacity, long maxTransfer) {
        this(capacity, maxTransfer, maxTransfer, 0);
    }

    /**
     * Constructor for creating a new empty source storage, with specific in/out transfer rates.
     *
     * @param capacity   The maximum amount of source that can be stored.
     * @param maxReceive The maximum amount of source that can be received per operation.
     * @param maxExtract The maximum amount of source that can be extracted per operation.
     */
    public SourceStorage(long capacity, long maxReceive, long maxExtract) {
        this(capacity, maxReceive, maxExtract, 0);
    }

    /**
     * Constructor for creating a new source storage, use to initialize with a specific amount of source.
     *
     * @param capacity   The maximum amount of source that can be stored.
     * @param maxReceive The maximum amount of source that can be received per operation.
     * @param maxExtract The maximum amount of source that can be extracted per operation.
     * @param source     The initial amount of source to create the storage with.
     */
    public SourceStorage(long capacity, long maxReceive, long maxExtract, long source) {
        this.capacity = Math.max(0, capacity);
        this.maxReceive = Math.max(0, maxReceive);
        this.maxExtract = Math.max(0, maxExtract);
        this.source = Math.clamp(source, 0, this.capacity);
    }

    /**
     * Dynamically adjust the maximum amount of source that can be extracted per operation.
     *
     * @param maxExtract The maximum amount of source that can be extracted per operation.
     */
    public void setMaxExtract(long maxExtract) {
        this.maxExtract = Math.max(0, maxExtract);
    }

    /**
     * Dynamically adjust the maximum amount of source that can be received per operation.
     *
     * @param maxReceive The maximum amount of source that can be received per operation.
     */
    public void setMaxReceive(long maxReceive) {
        this.maxReceive = Math.max(0, maxReceive);
    }

    @Override
    public int getMaxExtract() {
        return ISourceCap.clampToInt(getMaxExtractLong());
    }

    @Override
    public int getMaxReceive() {
        return ISourceCap.clampToInt(getMaxReceiveLong());
    }

    @Override
    public long getMaxExtractLong() {
        return maxExtract;
    }

    @Override
    public long getMaxReceiveLong() {
        return maxReceive;
    }

    @Override
    public void setSource(int source) {
        setSource((long) source);
    }

    @Override
    public void setSource(long source) {
        this.source = Math.clamp(source, 0, this.capacity);
    }

    /**
     * Adds source to the tile, can be simulated to check the max amount that can be received.
     *
     * @param toReceive The amount of source to receive.
     * @param simulate  If the action should be simulated.
     * @return The amount of source received.
     * Calls onContentsChanged() if source is received.
     */
    @Override
    public int receiveSource(int toReceive, boolean simulate) {
        return ISourceCap.clampToInt(receiveSource((long) toReceive, simulate));
    }

    @Override
    public long receiveSource(long toReceive, boolean simulate) {
        if (!canReceive() || toReceive <= 0) {
            return 0;
        }

        long sourceReceived = Math.min(this.capacity - this.source, Math.min(this.maxReceive, toReceive));
        if (!simulate && sourceReceived > 0) {
            this.source += sourceReceived;
            onContentsChanged();
        }
        return sourceReceived;
    }


    /**
     * Removes source from the tile, can be simulated to check the max amount that can be extracted.
     *
     * @param toExtract The amount of source to extract.
     * @param simulate  If the action should be simulated.
     * @return The amount of source extracted.
     * Calls onContentsChanged() if source is extracted.
     */
    @Override
    public int extractSource(int toExtract, boolean simulate) {
        return ISourceCap.clampToInt(extractSource((long) toExtract, simulate));
    }

    @Override
    public long extractSource(long toExtract, boolean simulate) {
        if (!canExtract() || toExtract <= 0) {
            return 0;
        }

        long sourceExtracted = Math.min(this.source, Math.min(this.maxExtract, toExtract));
        if (!simulate && sourceExtracted > 0) {
            this.source -= sourceExtracted;
            onContentsChanged();
        }

        return sourceExtracted;
    }

    @Override
    public int getSource() {
        return ISourceCap.clampToInt(getSourceLong());
    }

    @Override
    public long getSourceLong() {
        return source;
    }

    @Override
    public void setMaxSource(int max) {
        setMaxSource((long) max);
    }

    @Override
    public void setMaxSource(long max) {
        capacity = Math.max(0, max);
        if (source > capacity) {
            source = capacity;
            onContentsChanged();
        }
    }

    @Override
    public int getSourceCapacity() {
        return ISourceCap.clampToInt(getSourceCapacityLong());
    }

    @Override
    public long getSourceCapacityLong() {
        return capacity;
    }

    /*
     * Checks if the tile can accept any source
     */
    @Override
    public boolean canAcceptSource(int source) {
        return receiveSource(source, true) > 0;
    }

    @Override
    public boolean canProvideSource(int source) {
        return extractSource(source, true) > 0;
    }

    @Override
    public boolean canReceive() {
        return this.maxReceive > 0;
    }

    @Override
    public boolean canExtract() {
        return this.maxExtract > 0;
    }

    @Override
    public void serialize(ValueOutput output) {
        output.putLong(SOURCE_TAG, getSourceLong());
    }

    @Override
    public void deserialize(ValueInput input) {
        input.getLong(SOURCE_TAG).ifPresent(this::setSource);
    }

    /**
     * Called when the contents of this storage have changed
     */
    public void onContentsChanged() {
    }

}
