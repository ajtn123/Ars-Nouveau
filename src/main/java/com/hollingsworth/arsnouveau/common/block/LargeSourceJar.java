package com.hollingsworth.arsnouveau.common.block;

import com.hollingsworth.arsnouveau.common.block.tile.LargeSourceJarTile;
import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** An aligned 3 × 3 × 3 Source jar unit. The center block holds the unit's saved share. */
public class LargeSourceJar extends ModBlock implements EntityBlock {
    public static final long UNIT_CAPACITY = 1_080_000L;
    private static final ScopedValue<BreakContext> BREAK_CONTEXT = ScopedValue.newInstance();

    public static final IntegerProperty PART_X = IntegerProperty.create("part_x", 0, 2);
    public static final IntegerProperty PART_Y = IntegerProperty.create("part_y", 0, 2);
    public static final IntegerProperty PART_Z = IntegerProperty.create("part_z", 0, 2);
    public static final BooleanProperty JOINED = BooleanProperty.create("joined");

    public static final int BASE_PIXELS = 6;
    public static final int TOP_PIXELS = 9;
    private static final VoxelShape[] SHAPES = new VoxelShape[54];

    static {
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                for (int z = 0; z < 3; z++)
                    for (int j = 0; j < 2; j++)
                        SHAPES[shapeIndex(x, y, z, j == 1)] = partShape(x, y, z, j == 1);
    }

    private final long unitCapacity;

    public LargeSourceJar(ResourceKey<Block> id) {
        this(id, UNIT_CAPACITY);
    }

    /** Subclasses with their own capacity also supply their own block entity type in {@link #newBlockEntity}. */
    protected LargeSourceJar(ResourceKey<Block> id, long unitCapacity) {
        super(Properties.of().setId(id).sound(SoundType.GLASS).strength(2.0F, 6.0F)
                .mapColor(MapColor.COLOR_PURPLE).noOcclusion().pushReaction(PushReaction.BLOCK)
                .isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false));
        registerDefaultState(stateDefinition.any().setValue(PART_X, 1).setValue(PART_Y, 1)
                .setValue(PART_Z, 1).setValue(JOINED, false));
        this.unitCapacity = unitCapacity;
    }

    public final long unitCapacity() {
        return unitCapacity;
    }

    public static boolean isCore(BlockState state) {
        return state.getValue(PART_X) == 1 && state.getValue(PART_Y) == 1 && state.getValue(PART_Z) == 1;
    }

    public static BlockPos corePos(BlockState state, BlockPos pos) {
        return pos.offset(1 - state.getValue(PART_X), 1 - state.getValue(PART_Y), 1 - state.getValue(PART_Z));
    }

    private static int shapeIndex(int x, int y, int z, boolean joined) {
        return ((x * 3 + y) * 3 + z) * 2 + (joined ? 1 : 0);
    }

    private static VoxelShape partShape(int px, int py, int pz, boolean joined) {
        List<int[]> boxes = new ArrayList<>();
        if (py == 0 && !joined) {
            boxes.add(new int[]{6, 0, 6, 42, BASE_PIXELS, 42});
            boxes.add(new int[]{9, BASE_PIXELS, 9, 39, 16, 39});
            boxes.add(new int[]{12, BASE_PIXELS, 6, 36, 15, 42});
            boxes.add(new int[]{6, BASE_PIXELS, 12, 42, 15, 36});
        } else if (py == 2 && !joined) {
            boxes.add(new int[]{9, 0, 9, 39, 7, 39});
            boxes.add(new int[]{12, 7, 12, 36, 10, 36});
            boxes.add(new int[]{9, 10, 9, 39, 16, 39});
        } else {
            boxes.add(new int[]{9, 0, 9, 39, 16, 39});
            if (py == 0) {
                boxes.add(new int[]{8, 0, 11, 40, 3, 37});
                boxes.add(new int[]{11, 0, 8, 37, 3, 40});
            }
        }
        int pillarBottom = py == 0 && !joined ? BASE_PIXELS : 0;
        for (int px0 : new int[]{7, 37}) {
            for (int pz0 : new int[]{7, 37}) {
                boxes.add(new int[]{px0, pillarBottom, pz0, px0 + 4, 16, pz0 + 4});
            }
        }
        VoxelShape shape = Shapes.empty();
        int cx = px * 16, cz = pz * 16;
        for (int[] bx : boxes) {
            int x0 = Math.max(bx[0], cx) - cx, x1 = Math.min(bx[3], cx + 16) - cx;
            int z0 = Math.max(bx[2], cz) - cz, z1 = Math.min(bx[5], cz + 16) - cz;
            if (x0 < x1 && z0 < z1) {
                shape = Shapes.or(shape, Block.box(x0, bx[1], z0, x1, bx[4], z1));
            }
        }
        return shape.optimize();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[shapeIndex(state.getValue(PART_X), state.getValue(PART_Y), state.getValue(PART_Z), state.getValue(JOINED))];
    }

    public BlockState partState(int x, int y, int z) {
        return defaultBlockState().setValue(PART_X, x).setValue(PART_Y, y).setValue(PART_Z, z);
    }

    public BlockState withJoined(BlockGetter level, BlockPos pos, BlockState state) {
        int y = state.getValue(PART_Y);
        boolean joined = false;
        if (y == 2) {
            joined = stacks(state, level.getBlockState(pos.above()));
        } else if (y == 0) {
            joined = stacks(level.getBlockState(pos.below()), state);
        }
        return state.getValue(JOINED) == joined ? state : state.setValue(JOINED, joined);
    }

    public static boolean stacks(BlockState lower, BlockState upper) {
        return lower.getBlock() instanceof LargeSourceJar && upper.is(lower.getBlock())
                && lower.getValue(PART_Y) == 2 && upper.getValue(PART_Y) == 0
                && lower.getValue(PART_X).equals(upper.getValue(PART_X)) && lower.getValue(PART_Z).equals(upper.getValue(PART_Z));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART_X, PART_Y, PART_Z, JOINED);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction side, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return side.getAxis() == Direction.Axis.Y ? withJoined(level, pos, state) : state;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                       ItemStack tool, boolean willHarvest, FluidState fluid) {
        if (!(level instanceof ServerLevel server) || isCore(state)) {
            return super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        }
        return ScopedValue.where(BREAK_CONTEXT, new BreakContext(player, tool, willHarvest))
                .call(() -> server.removeBlock(pos, false));
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        BlockPos core = corePos(state, pos);
        if (isCore(state)) {
            for (BlockPos part : BlockPos.betweenClosed(core.offset(-1, -1, -1), core.offset(1, 1, 1))) {
                if (part.equals(core) || !level.isLoaded(part)) {
                    continue;
                }
                BlockState partState = level.getBlockState(part);
                if (partState.is(this) && corePos(partState, part).equals(core)) {
                    level.setBlock(part, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
            LargeSourceJarTile.refreshColumn(level, core.below(3));
            LargeSourceJarTile.refreshColumn(level, core.above(3));
        } else if (level.isLoaded(core)) {
            BlockState coreState = level.getBlockState(core);
            if (coreState.is(this) && isCore(coreState)) {
                if (BREAK_CONTEXT.isBound()) {
                    BreakContext context = BREAK_CONTEXT.get();
                    if (context.willHarvest() && !context.player().isCreative()) {
                        Block.dropResources(coreState, level, core, level.getBlockEntity(core), context.player(), context.tool());
                    }
                    level.removeBlock(core, false);
                } else {
                    level.destroyBlock(core, true);
                }
            }
        }
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (!isCore(state) || !(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof LargeSourceJarTile tile)) {
            return List.of();
        }
        ItemStack stack = new ItemStack(this);
        if (tile.getUnitSource() > 0) {
            stack.set(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(tile.getUnitSource()));
        }
        return List.of(stack);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        LargeSourceJarTile tile = LargeSourceJarTile.coreAt(level, corePos(state, pos));
        return tile == null ? 0 : tile.getComparatorSignal();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isCore(state) ? new LargeSourceJarTile(pos, state) : null;
    }

    private record BreakContext(Player player, ItemStack tool, boolean willHarvest) {}
}
