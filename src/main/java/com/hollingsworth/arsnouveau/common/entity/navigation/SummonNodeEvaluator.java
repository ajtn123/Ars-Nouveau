package com.hollingsworth.arsnouveau.common.entity.navigation;

import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

/** Knows where a ground mob can walk. Unlike the game's own version, it also knows ladders, roads and blocks with any shape. */
class SummonNodeEvaluator extends WalkNodeEvaluator {
    /** How far below a target in the air to look for the ground. */
    private static final int DROP = 4;

    private final Long2BooleanMap roads = new Long2BooleanOpenHashMap();
    Predicate<BlockState> road = state -> false;

    @Override
    public void done() {
        roads.clear();
        super.done();
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z), below = pos.below();
        if (isObstacle(context, pos)) return PathType.BLOCKED;
        PathType type = super.getPathType(context, x, y, z);
        if (type == PathType.DAMAGING && isObstacle(context, below)) return PathType.BLOCKED;
        if (type == PathType.OPEN && (isObstacle(context, below) || isClimbable(context, pos) || isClimbable(context, below))) {
            return PathType.WALKABLE;
        }
        return type;
    }

    /**
     * Whether a block that the game lets mobs path through is in their way. These are blocks with a partial shape, such as pipes and
     * sourcelinks, and cacti, because Starbuncles do not mind damaging blocks such as berry bushes.
     */
    private static boolean isObstacle(PathfindingContext context, BlockPos pos) {
        PathType type = context.getPathTypeFromState(pos.getX(), pos.getY(), pos.getZ());
        if (type != PathType.OPEN && type != PathType.DAMAGING) return false;
        BlockState state = context.getBlockState(pos);
        return !state.isAir() && !state.is(BlockTags.CLIMBABLE) && state.getCollisionShape(context.level(), pos).max(Direction.Axis.Y) > 0.5;
    }

    @Override
    public int getNeighbors(Node[] neighbors, Node node) {
        int count = super.getNeighbors(neighbors, node);
        BlockPos pos = node.asBlockPos();
        if (isClimbable(currentContext, pos)) count = addNeighbor(neighbors, count, pos.above());
        if (isClimbable(currentContext, pos.below())) count = addNeighbor(neighbors, count, pos.below());
        return count;
    }

    private int addNeighbor(Node[] neighbors, int count, BlockPos pos) {
        if (!canStand(pos)) return count;
        Node node = getNode(pos);
        if (node.closed) return count;
        node.type = getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        node.costMalus = Math.max(node.costMalus, mob.getPathfindingMalus(node.type));
        neighbors[count] = node;
        return count + 1;
    }

    /** Mobs that take up several blocks can not climb. */
    private boolean isClimbable(PathfindingContext context, BlockPos pos) {
        return entityWidth == 1 && context.getBlockState(pos).is(BlockTags.CLIMBABLE);
    }

    private boolean canStand(BlockPos pos) {
        PathType type = getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return type != PathType.OPEN && mob.getPathfindingMalus(type) >= 0;
    }

    /** Whether the mob would walk on or in a road block here. Only valid during a search. */
    boolean isRoad(Node node) {
        return roads.computeIfAbsent(BlockPos.asLong(node.x, node.y, node.z), key -> {
            BlockPos pos = node.asBlockPos();
            return road.test(currentContext.getBlockState(pos.below())) || road.test(currentContext.getBlockState(pos));
        });
    }

    /** Finds the places where the mob can stand with its middle within reach of the target's middle. */
    Set<BlockPos> placesNear(Level level, Mob mob, BlockPos target, double reach) {
        int around = Mth.ceil(reach) + 1;
        prepare(new PathNavigationRegion(level, target.offset(-around, -around - DROP, -around), target.offset(around, around, around)), mob);
        for (int i = 0; i < DROP && getCachedPathType(target.getX(), target.getY(), target.getZ()) == PathType.OPEN; i++) {
            target = target.below();
        }
        Set<BlockPos> places = new HashSet<>();
        Vec3 middle = Vec3.atCenterOf(target);
        for (BlockPos pos : BlockPos.betweenClosed(target.offset(-around, -around, -around), target.offset(around, around, around))) {
            Vec3 stand = closestPoint(level, mob, pos, target).add(0, 0.5, 0);
            if (stand.closerThan(middle, reach) && canStand(pos)) places.add(pos.immutable());
        }
        done();
        return places;
    }

    /** The point closest to the target at which a mob can stand in a place. Wide mobs take up several blocks. */
    static Vec3 closestPoint(BlockGetter level, Mob mob, BlockPos place, BlockPos target) {
        double margin = mob.getBbWidth() / 2, size = Mth.floor(mob.getBbWidth() + 1);
        return new Vec3(Mth.clamp(target.getX() + 0.5, place.getX() + margin, place.getX() + size - margin), getFloorLevel(level, place),
                Mth.clamp(target.getZ() + 0.5, place.getZ() + margin, place.getZ() + size - margin));
    }
}
