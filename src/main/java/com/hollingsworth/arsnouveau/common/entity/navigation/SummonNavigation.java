package com.hollingsworth.arsnouveau.common.entity.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

/**
 * The navigation of Starbuncles and Amethyst Golems. Beyond the game's ground navigation, it stops within reach of solid blocks
 * such as chests, prefers roads, climbs ladders and gets past obstacles that the search does not see. It can be told the same
 * target every tick, because it only searches again when that may change the result.
 */
public class SummonNavigation extends GroundPathNavigation {
    /**
     * What the search counts for each block. It values the remaining distance at 1.5 for each block, so with a higher cost it also
     * looks for roads beside the straight way, and with a lower one it follows a road.
     */
    private static final float GROUND_COST = 2, ROAD_COST = 0.5F;
    /** How far a mob may stop from the point it walks to. */
    private static final double TOLERANCE = 0.2;
    /** Ticks before the mob searches again from the same place. */
    private static final int SEARCH_DELAY = 40;
    private static final int SKIPPED_PLACES = 5;
    private static final double SWIM_SPEED = 2;

    private final int range;
    private BooleanSupplier canSkip = () -> false;
    private @Nullable BlockPos destination;
    private double reach;
    private BlockPos searchedFrom = BlockPos.ZERO;
    private long searchedAt;
    private @Nullable BlockPos stuckAt;

    /** @param range the longest path to search for, in blocks. Farther targets take several searches on the way. */
    public SummonNavigation(Mob mob, Level level, int range) {
        super(mob, level);
        this.range = range;
        setRequiredPathLength(range * GROUND_COST); // This also sets how many places a search may visit, 16 for each.
        setCanFloat(true);
    }

    /** Sets the blocks that the mob prefers to walk on. */
    public void setRoads(Predicate<BlockState> road) {
        evaluator().road = road;
    }

    /** Sets when the mob may jump ahead on its path after it got stuck in the same place twice. */
    public void setCanSkip(BooleanSupplier canSkip) {
        this.canSkip = canSkip;
    }

    private SummonNodeEvaluator evaluator() {
        return (SummonNodeEvaluator) nodeEvaluator;
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        SummonNodeEvaluator evaluator = new SummonNodeEvaluator();
        nodeEvaluator = evaluator;
        return new PathFinder(evaluator, maxVisitedNodes) {
            @Override
            protected float distance(Node from, Node to) {
                return super.distance(from, to) * (evaluator.isRoad(to) ? ROAD_COST : GROUND_COST);
            }
        };
    }

    /**
     * Walks to where the mob's middle is within reach of the target's middle, or else as close as it can get.
     *
     * @return whether the path leads there. While the mob falls there is no path.
     */
    public boolean moveNear(BlockPos target, double reach, double speed) {
        if (path == null || !target.equals(destination) || reach != this.reach || isDone() && canSearchAgain()) {
            destination = target.immutable();
            this.reach = reach;
            path = null;
            moveTo(search(target, reach, range), speed);
            searchedFrom = mob.blockPosition();
            searchedAt = level.getGameTime();
        }
        speedModifier = speed;
        return path != null && path.canReach();
    }

    private boolean canSearchAgain() {
        return !mob.blockPosition().equals(searchedFrom) || level.getGameTime() - searchedAt >= SEARCH_DELAY;
    }

    /** Whether a path of at most this many blocks leads within reach of the target. */
    public boolean canReach(BlockPos target, double reach, int maxLength) {
        Path found = search(target, reach, maxLength);
        return found != null && found.canReach();
    }

    private @Nullable Path search(BlockPos target, double reach, int maxLength) {
        if (!canUpdatePath()) return null;
        Set<BlockPos> places = evaluator().placesNear(level, mob, target, reach - TOLERANCE);
        if (places.isEmpty()) places = Set.of(target);
        float maxCost = maxLength * GROUND_COST;
        return createPath(places, maxLength + 8 - (int) maxCost, false, 0, maxCost); // Loads the area up to maxLength + 8.
    }

    @Override
    public boolean moveTo(double x, double y, double z, double speed) {
        moveNear(BlockPos.containing(x, y, z), 1.5, speed);
        return !isDone();
    }

    @Override
    public boolean moveTo(Entity target, double speed) {
        return moveTo(target.getX(), target.getY(), target.getZ(), speed);
    }

    /** The game calls this when a block changes near the path. */
    @Override
    public void recomputePath() {
        hasDelayedRecomputation = level.getGameTime() - timeLastRecompute <= 20 || !canUpdatePath();
        if (hasDelayedRecomputation || destination == null || isDone()) return;
        timeLastRecompute = level.getGameTime();
        path = null;
        moveNear(destination, reach, speedModifier);
    }

    @Override
    protected boolean canUpdatePath() {
        return super.canUpdatePath() || mob.onClimbable();
    }

    @Override
    public void tick() {
        super.tick();
        if (isDone() || climb()) return;
        MoveControl control = mob.getMoveControl();
        Vec3 next = lastStep();
        if (next == null) next = new Vec3(control.getWantedX(), control.getWantedY(), control.getWantedZ());
        control.setWantedPosition(next.x, next.y, next.z, mob.isInWater() ? speedModifier * SWIM_SPEED : speedModifier);
    }

    /** Moves straight up or down on a ladder, where the game's move control always jumps. */
    private boolean climb() {
        BlockPos next = path.getNextNodePos();
        if (!mob.onClimbable() || next.getX() != mob.getBlockX() || next.getZ() != mob.getBlockZ()) return false;
        Vec3 way = path.getNextEntityPos(mob).subtract(mob.position());
        mob.getMoveControl().setWait();
        mob.setDeltaMovement(way.x / 4, mob.getDeltaMovement().y, way.z / 4);
        if (way.y > 0) mob.getJumpControl().jump();
        return true;
    }

    @Override
    protected void followThePath() {
        Vec3 end = lastStep();
        if (end == null) {
            super.followThePath();
        } else if (mob.position().subtract(end).horizontalDistance() < TOLERANCE && Math.abs(mob.getY() - end.y) < 1) {
            path.advance();
        } else {
            doStuckDetection(getTempMobPos());
        }
    }

    /** Where the mob has to stop, once nothing else is left of a path that leads to its destination. */
    private @Nullable Vec3 lastStep() {
        if (destination == null || isDone() || !path.canReach() || path.getNextNodeIndex() < path.getNodeCount() - 1) return null;
        return SummonNodeEvaluator.closestPoint(level, mob, path.getNextNodePos(), destination);
    }

    /** The game's version drops the path when the mob makes no progress. */
    @Override
    protected void doStuckDetection(Vec3 mobPos) {
        Path walked = path;
        super.doStuckDetection(mobPos);
        if (walked == null || path != null) return;
        if (stuckAt == null || !stuckAt.closerThan(mob.blockPosition(), 2)) {
            stuckAt = mob.blockPosition();
        } else if (canSkip.getAsBoolean()) {
            skipAhead(walked);
            stuckAt = null;
        }
    }

    private void skipAhead(Path walked) {
        int next = walked.getNextNodeIndex();
        for (int i = Math.min(next + SKIPPED_PLACES, walked.getNodeCount()) - 1; i >= next; i--) {
            Vec3 place = walked.getEntityPosAtNode(mob, i);
            place = new Vec3(place.x, WalkNodeEvaluator.getFloorLevel(level, walked.getNodePos(i)), place.z);
            if (level.noCollision(mob, mob.getDimensions(mob.getPose()).makeBoundingBox(place))) {
                mob.teleportTo(place.x, place.y, place.z);
                return;
            }
        }
    }
}
