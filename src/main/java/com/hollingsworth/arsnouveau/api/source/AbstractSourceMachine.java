package com.hollingsworth.arsnouveau.api.source;

import com.hollingsworth.arsnouveau.api.util.IWololoable;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.common.block.tile.ModdedTile;
import com.hollingsworth.arsnouveau.common.capability.SourceStorage;
import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
//TODO: Make relevant source methods final and defaulted in interface
public abstract class AbstractSourceMachine extends ModdedTile implements ISourceTile, IWololoable {

    @Override
    public ISourceCap getSourceCapability() {
        return getSourceStorage();
    }

    private ParticleColor color = ParticleColor.defaultParticleColor();
    public static final String SOURCE_TAG = SourceStorage.SOURCE_TAG;
    public static String COLOR_TAG = "color";

    public AbstractSourceMachine(BlockEntityType<?> manaTile, BlockPos pos, BlockState state) {
        super(manaTile, pos, state);
    }

    public @Nullable SourceStorage sourceStorage;

    public @NotNull SourceStorage getSourceStorage() {
        if (sourceStorage == null) {
            sourceStorage = createDefaultStorage();
            if (level != null) level.invalidateCapabilities(worldPosition);
        }
        return sourceStorage;
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        this.sourceStorage = createDefaultStorage();
        this.sourceStorage.deserialize(input);
        color = ParticleColor.fromInt(input.getIntOr(COLOR_TAG, 0));
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        getSourceStorage().serialize(output);
        output.putInt(COLOR_TAG, getColor().getColor());
    }

    protected @NotNull SourceStorage createDefaultStorage(){
        return new SourceStorage(10000, 1000, 1000, 0) {
            public void onContentsChanged() {
                AbstractSourceMachine.this.updateBlock();
            }
        };
    }

    @Override
    public int setSource(int source) {
        return ISourceCap.clampToInt(setSourceLong(source));
    }

    @Override
    public long setSourceLong(long source) {
        getSourceStorage().setSource(source);
        updateBlock();
        return getSourceLong();
    }

    public boolean updateBlock() {
        if (level != null) {
            // force update the capability
            BlockState state = level.getBlockState(worldPosition);
            level.sendBlockUpdated(worldPosition, state, state, 3);
            setChanged();
            return true;
        }
        return false;
    }

    @Override
    public int addSource(int source, boolean simulate) {
        return getSourceStorage().receiveSource(source, simulate);
    }

    @Override
    public int addSource(int source) {
        return ISourceCap.clampToInt(addSourceLong(source));
    }

    @Override
    public long addSourceLong(long source) {
        long current = getSourceLong();
        return setSourceLong(current + Math.clamp(source, -current, getMaxSourceLong() - current));
    }

    @Override
    public int getSource() {
        return ISourceCap.clampToInt(getSourceLong());
    }

    @Override
    public long getSourceLong() {
        return getSourceStorage().getSourceLong();
    }

    @Override
    public int getTransferRate() {
        return ISourceCap.clampToInt(getTransferRateLong());
    }

    @Override
    public long getTransferRateLong() {
        return getSourceStorage().getMaxExtractLong();
    }

    @Override
    public int removeSource(int source, boolean simulate) {
        return getSourceStorage().extractSource(source, simulate);
    }

    @Override
    public int removeSource(int source) {
        return ISourceCap.clampToInt(removeSourceLong(source));
    }

    @Override
    public long removeSourceLong(long source) {
        long current = getSourceLong();
        if (source == 0) {
            return current;
        }
        return setSourceLong(current - Math.clamp(source, current - getMaxSourceLong(), current));
    }

    @Override
    public int getMaxSource() {
        return ISourceCap.clampToInt(getMaxSourceLong());
    }

    @Override
    public long getMaxSourceLong() {
        return getSourceStorage().getSourceCapacityLong();
    }

    public boolean canAcceptSource() {
        return getSourceLong() < getMaxSourceLong();
    }

    public boolean canProvideSource() {
        return getSourceLong() > 0;
    }

    public boolean canAcceptSource(int source) {
        return this.getSourceStorage().canAcceptSource(source);
    }

    /**
     * Transfers the maximum possible amount of source from one tile to another.
     * Takes the maximum transfer rate of the two tiles into account, and the space remaining.
     *
     * @return The amount of source that was transferred.
     */
    public int transferSource(ISourceTile from, ISourceTile to) {
        ISourceCap origin = from.getSourceCapability();
        ISourceCap destination = to.getSourceCapability();
        if (origin != null && destination != null) {
            return transferSource(origin, destination);
        }
        return transferSource(from, to, ISourceCap.clampToInt(from.getTransferRateLong()));
    }

    /*
     * Transfers the maximum possible amount of source from one SourceStorage to another,
     * checking the transfer rate of the source and destination via simulation.
     */
    public int transferSource(ISourceCap from, ISourceCap to) {
        return ISourceCap.clampToInt(transferSource(from, to, from.getMaxExtractLong()));
    }

    public int transferSource(ISourceCap from, ISourceCap to, int amount) {
        return ISourceCap.clampToInt(transferSource(from, to, (long) amount));
    }

    public long transferSource(ISourceCap from, ISourceCap to, long amount) {
        if (from == to || amount <= 0) {
            return 0;
        }
        long accepted = to.receiveSource(from.extractSource(amount, true), true);
        if (accepted <= 0) {
            return 0;
        }
        long prior = from.getSourceLong();
        long extracted = from.extractSource(accepted, false);
        long delivered = to.receiveSource(extracted, false);
        if (delivered < extracted && from.getSourceLong() < prior) {
            from.setSource(Math.min(prior, from.getSourceLong() + (extracted - delivered)));
        }
        return delivered;
    }

    /**
     * TODO: 1.22 remove
     * Gets the maximum amount of source that can be transferred from one tile to another.
     */
    @Deprecated(forRemoval = true)
    public int getTransferRate(ISourceTile from, ISourceTile to) {
        return getTransferRate(from, to, from.getTransferRate());
    }

    @Deprecated(forRemoval = true)
    public int getTransferRate(ISourceTile from, ISourceTile to, int fromTransferRate) {
        return ISourceCap.clampToInt(Math.min(Math.min(fromTransferRate, from.getSourceLong()), to.getMaxSourceLong() - to.getSourceLong()));
    }

    @Deprecated(forRemoval = true)
    public int transferSource(ISourceTile from, ISourceTile to, int fromTransferRate) {
        int transferRate = getTransferRate(from, to, fromTransferRate);
        if (transferRate == 0)
            return 0;
        from.removeSourceLong(transferRate);
        to.addSourceLong(transferRate);
        return transferRate;
    }

    @Override
    public ParticleColor getColor() {
        return color;
    }

    @Override
    public void setColor(ParticleColor color) {
        this.color = color;
    }

    @Override
    protected void applyImplicitComponents(@NotNull DataComponentGetter pComponentInput) {
        super.applyImplicitComponents(pComponentInput);
        var fill = pComponentInput.getOrDefault(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(0));
        getSourceStorage().setSource(fill.amount());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NotNull Builder pComponents) {
        super.collectImplicitComponents(pComponents);
        pComponents.set(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(getSourceLong()));
    }
}

