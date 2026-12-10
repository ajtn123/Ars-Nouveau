package com.hollingsworth.arsnouveau.api.source;

import net.minecraft.core.BlockPos;

public class SourceProvider implements ISpecialSourceProvider {
    private final ISourceTile tile;
    private final BlockPos pos;
    private final boolean isValid;

    public SourceProvider(ISourceTile tile, BlockPos pos) {
        this.tile = tile;
        this.pos = pos;
        this.isValid = tile != null;
    }

    public SourceProvider(ISpecialSourceProvider specialSourceProvider){
        this.tile = specialSourceProvider.getSource();
        this.pos = specialSourceProvider.getCurrentPos();
        isValid = specialSourceProvider.isValid();
    }

    public static SourceProvider fromCapability(ISourceCap capability, BlockPos pos) {
        return new SourceProvider(new CapabilityTile(capability), pos);
    }

    @Override
    public ISourceTile getSource() {
        return tile;
    }

    @Override
    public boolean isValid() {
        return isValid;
    }

    @Override
    public BlockPos getCurrentPos() {
        return pos;
    }

    private record CapabilityTile(ISourceCap capability) implements ISourceTile {
        @Override
        public ISourceCap getSourceCapability() {
            return capability;
        }

        @Override
        public boolean canAcceptSource() {
            return capability.canReceive();
        }

        @Override
        public int getTransferRate() {
            return capability.getMaxExtract();
        }

        @Override
        public long getTransferRateLong() {
            return capability.getMaxExtractLong();
        }

        @Override
        public int getSource() {
            return capability.getSource();
        }

        @Override
        public long getSourceLong() {
            return capability.getSourceLong();
        }

        @Override
        public int getMaxSource() {
            return capability.getSourceCapacity();
        }

        @Override
        public long getMaxSourceLong() {
            return capability.getSourceCapacityLong();
        }

        @Override
        public int setSource(int source) {
            return ISourceCap.clampToInt(setSourceLong(source));
        }

        @Override
        public long setSourceLong(long source) {
            capability.setSource(source);
            return capability.getSourceLong();
        }

        @Override
        public int addSource(int source) {
            return ISourceCap.clampToInt(addSourceLong(source));
        }

        @Override
        public long addSourceLong(long source) {
            capability.receiveSource(source, false);
            return capability.getSourceLong();
        }

        @Override
        public int addSource(int source, boolean simulate) {
            return capability.receiveSource(source, simulate);
        }

        @Override
        public int removeSource(int source) {
            return ISourceCap.clampToInt(removeSourceLong(source));
        }

        @Override
        public long removeSourceLong(long source) {
            capability.extractSource(source, false);
            return capability.getSourceLong();
        }

        @Override
        public int removeSource(int source, boolean simulate) {
            return capability.extractSource(source, simulate);
        }
    }
}
