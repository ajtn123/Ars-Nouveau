package com.hollingsworth.arsnouveau.common.block.tile;

import com.hollingsworth.arsnouveau.client.container.NumberFormatUtil;
import com.hollingsworth.arsnouveau.common.block.LargeSourceJar;
import com.hollingsworth.arsnouveau.common.capability.SourceStorage;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class LargeSourceJarTile extends SourceJarTile {
    private long unitSource;

    public LargeSourceJarTile(BlockPos pos, BlockState state) {
        this(BlockRegistry.LARGE_SOURCE_JAR_TILE.get(), pos, state);
    }

    protected LargeSourceJarTile(BlockEntityType<? extends LargeSourceJarTile> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public long unitCapacity() {
        return ((LargeSourceJar) getBlockState().getBlock()).unitCapacity();
    }

    @Nullable
    public static LargeSourceJarTile coreAt(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof LargeSourceJarTile tile && !tile.isRemoved()
                ? tile : null;
    }

    public static void refreshColumn(ServerLevel level, BlockPos corePos) {
        LargeSourceJarTile core = coreAt(level, corePos);
        if (core != null) {
            core.column().forEach(LargeSourceJarTile::notifyComparators);
        }
    }

    public BlockPos columnOrigin() {
        return lowestUnit().getBlockPos();
    }

    @Override
    public SourceStorage getSourceCapability() {
        return lowestUnit().getSourceStorage();
    }

    private LargeSourceJarTile lowestUnit() {
        LargeSourceJarTile unit = this;
        if (level != null && !isRemoved()) {
            for (LargeSourceJarTile below; (below = unit.adjacentUnit(false)) != null;) {
                unit = below;
            }
        }
        return unit;
    }

    @Nullable
    private LargeSourceJarTile adjacentUnit(boolean above) {
        BlockPos pos = getBlockPos();
        BlockPos lowerSurface = above ? pos.above() : pos.below(2);
        if (!LargeSourceJar.stacks(level.getBlockState(lowerSurface), level.getBlockState(lowerSurface.above()))) {
            return null;
        }
        return coreAt(level, above ? pos.above(3) : pos.below(3));
    }

    private List<LargeSourceJarTile> column() {
        if (level == null || isRemoved()) {
            return List.of(this);
        }
        List<LargeSourceJarTile> units = new ArrayList<>();
        for (LargeSourceJarTile unit = lowestUnit(); unit != null; unit = unit.adjacentUnit(true)) {
            units.add(unit);
        }
        return units;
    }

    public long getUnitSource() {
        return unitSource;
    }

    public void initializeUnit(long amount) {
        setUnitSource(Math.clamp(amount, 0, unitCapacity()));
        List<LargeSourceJarTile> units = column();
        distribute(units, total(units));
        units.forEach(LargeSourceJarTile::notifyComparators);
    }

    private void setUnitSource(long amount) {
        if (unitSource != amount) {
            unitSource = amount;
            setChanged();
            updateBlock();
        }
    }

    @Override
    protected SourceStorage createDefaultStorage() {
        return new ColumnStorage();
    }

    @Override
    public boolean updateBlock() {
        if (level instanceof ServerLevel) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
        return level != null;
    }

    private void notifyComparators() {
        if (level instanceof ServerLevel server) {
            BlockPos pos = getBlockPos();
            for (BlockPos part : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if ((part.getX() != pos.getX() || part.getZ() != pos.getZ()) && server.isLoaded(part)) {
                    server.updateNeighbourForOutputSignal(part, getBlockState().getBlock());
                }
            }
        }
    }

    private static long total(List<LargeSourceJarTile> units) {
        return units.stream().mapToLong(LargeSourceJarTile::getUnitSource).sum();
    }

    private void distribute(List<LargeSourceJarTile> units, long amount) {
        int oldSignal = comparatorSignal(total(units), units.size());
        long remaining = amount;
        for (LargeSourceJarTile unit : units) {
            long share = Math.min(unitCapacity(), remaining);
            unit.setUnitSource(share);
            remaining -= share;
        }
        if (oldSignal != comparatorSignal(amount, units.size())) {
            units.forEach(LargeSourceJarTile::notifyComparators);
        }
    }

    public int getComparatorSignal() {
        List<LargeSourceJarTile> units = column();
        return comparatorSignal(total(units), units.size());
    }

    private int comparatorSignal(long source, int units) {
        return source <= 0 ? 0 : (int) Math.min(15, (source - 1) / ((units * unitCapacity() - 1) / 14) + 1);
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        List<LargeSourceJarTile> units = column();
        long stored = total(units);
        long capacity = units.size() * unitCapacity();
        tooltip.add(Component.translatable("ars_nouveau.source_jar.fullness", NumberFormatUtil.exact(stored * 100.0 / capacity)));
        tooltip.add(Component.translatable("ars_nouveau.large_source_jar.amount", NumberFormatUtil.exact(stored), NumberFormatUtil.exact(capacity)));
    }

    private class ColumnStorage extends SourceStorage {
        ColumnStorage() {
            super(unitCapacity());
        }

        @Override
        public long getSourceLong() {
            return total(column());
        }

        @Override
        public long getSourceCapacityLong() {
            return column().size() * unitCapacity();
        }

        @Override
        public void setSource(long amount) {
            List<LargeSourceJarTile> units = column();
            distribute(units, Math.clamp(amount, 0, units.size() * unitCapacity()));
        }

        @Override
        public long receiveSource(long amount, boolean simulate) {
            List<LargeSourceJarTile> units = column();
            long current = total(units);
            long accepted = Math.clamp(amount, 0, Math.min(getMaxReceiveLong(), units.size() * unitCapacity() - current));
            if (!simulate && accepted > 0) {
                distribute(units, current + accepted);
            }
            return accepted;
        }

        @Override
        public long extractSource(long amount, boolean simulate) {
            List<LargeSourceJarTile> units = column();
            long current = total(units);
            long extracted = Math.clamp(amount, 0, Math.min(getMaxExtractLong(), current));
            if (!simulate && extracted > 0) {
                distribute(units, current - extracted);
            }
            return extracted;
        }

        @Override
        public void setMaxSource(long max) {
            // The amount of connected jar units determines capacity.
        }

        @Override
        public void serialize(ValueOutput output) {
            output.putLong(SOURCE_TAG, unitSource);
        }

        @Override
        public void deserialize(ValueInput input) {
            unitSource = Math.clamp(input.getLongOr(SOURCE_TAG, 0), 0, unitCapacity());
        }
    }
}
