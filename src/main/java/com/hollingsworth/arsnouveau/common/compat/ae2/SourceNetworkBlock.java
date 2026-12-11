package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class SourceNetworkBlock extends AEBaseEntityBlock<SourceNetworkBlockEntity> {
    private static final IntegerProperty SIGNAL = IntegerProperty.create("fill_signal", 0, 15);
    private static final VoxelShape JAR_SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 2, 14),
            Block.box(3, 2, 3, 13, 16, 13));
    private final boolean jar;

    SourceNetworkBlock(Properties properties, boolean jar) {
        super(properties);
        this.jar = jar;
        registerDefaultState(defaultBlockState().setValue(SIGNAL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SIGNAL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return jar ? JAR_SHAPE : super.getShape(state, level, pos, context);
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return jar; }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(SIGNAL);
    }

    static void updateJar(Level level, BlockPos pos, BlockState state, SourceNetworkBlockEntity jar) {
        if (level.getGameTime() % 20 != 0) return;
        long stored = jar.getSourceStorage().getSourceLong();
        long capacity = stored == 0 ? 0 : jar.getSourceStorage().getSourceCapacityLong();
        int signal = stored <= 0 || capacity <= 0 ? 0 : Math.clamp(1 + (int) (14.0 * stored / capacity), 1, 15);
        if (signal != state.getValue(SIGNAL)) {
            level.setBlock(pos, state.setValue(SIGNAL, signal), Block.UPDATE_CLIENTS);
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }
}

final class SourceNetworkBlockEntity extends AENetworkedBlockEntity {
    private final AE2SourceStorage storage;

    SourceNetworkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean jar) {
        super(type, pos, state);
        var node = getMainNode().setVisualRepresentation(state.getBlock()).setIdlePowerUsage(jar ? 1.0 : 0.0);
        if (jar) {
            node.setFlags(appeng.api.networking.GridFlags.REQUIRE_CHANNEL);
        }
        storage = jar ? new NetworkSourceStorage(node, this) : new SourceEnergyStorage(node);
    }

    AE2SourceStorage getSourceStorage() { return storage; }
}
