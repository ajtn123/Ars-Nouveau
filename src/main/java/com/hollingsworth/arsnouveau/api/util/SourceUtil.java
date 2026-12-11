package com.hollingsworth.arsnouveau.api.util;

import java.util.function.Predicate;
import com.hollingsworth.arsnouveau.common.block.tile.LargeSourceJarTile;
import com.hollingsworth.arsnouveau.common.block.LargeSourceJar;
import com.hollingsworth.arsnouveau.api.source.*;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import com.hollingsworth.arsnouveau.common.entity.EntityFollowProjectile;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.*;

public class SourceUtil {

    public static List<ISpecialSourceProvider> canGiveSource(BlockPos pos, Level world, int range) {
        return findProviders(pos, world, range, true);
    }

    public static List<ISpecialSourceProvider> canTakeSource(BlockPos pos, Level world, int range) {
        return findProviders(pos, world, range, false);
    }

    private static List<ISpecialSourceProvider> findProviders(BlockPos center, Level level, int range, boolean insert) {
        var providers = findJars(center, level, range, insert ? SourceJarTile::canAcceptSource : jar -> jar.getSourceLong() > 0);
        var nearby = new ArrayList<ISpecialSourceProvider>();

        int minX = SectionPos.blockToSectionCoord(center.getX() - range);
        int maxX = SectionPos.blockToSectionCoord(center.getX() + range);
        int minZ = SectionPos.blockToSectionCoord(center.getZ() - range);
        int maxZ = SectionPos.blockToSectionCoord(center.getZ() + range);
        for (int chunkX = minX; chunkX <= maxX; chunkX++) {
            for (int chunkZ = minZ; chunkZ <= maxZ; chunkZ++) {
                var chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (var entry : chunk.getBlockEntities().entrySet()) {
                    BlockPos pos = entry.getKey();
                    var tile = entry.getValue();
                    if (tile.isRemoved() || tile instanceof SourceJarTile || tile instanceof ImbuementTile
                            || pos.equals(center) || Math.abs(pos.getX() - center.getX()) > range
                            || Math.abs(pos.getY() - center.getY()) > range || Math.abs(pos.getZ() - center.getZ()) > range) {
                        continue;
                    }
                    boolean internalMachine = tile instanceof AbstractSourceMachine;
                    if (insert && internalMachine) {
                        continue;
                    }
                    ISourceCap capability = sourceCapabilityAt(level, center, pos);
                    if (capability != null && (insert ? capability.allowsNearbyInsertion() && capability.canReceive()
                            : capability.allowsNearbyExtraction() && capability.canExtract())) {
                        nearby.add(tile instanceof AbstractSourceMachine machine && capability == machine.getSourceStorage()
                                ? new SourceProvider(machine, pos) : SourceProvider.fromCapability(capability, pos));
                    }
                }
            }
        }

        nearby.sort(Comparator.comparingInt((ISpecialSourceProvider provider) -> provider.getCurrentPos().distManhattan(center))
                .thenComparing(ISpecialSourceProvider::getCurrentPos));
        if (insert) {
            nearby.addAll(SourceManager.INSTANCE.canGiveSourceNearby(center, level, range));
        } else {
            SourceManager.INSTANCE.canTakeSourceNearby(center, level, range).stream()
                    .filter(provider -> provider.getSource().getSourceLong() > 0).forEach(nearby::add);
        }
        Set<Object> usedStorages = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<BlockPos> usedPositions = new HashSet<>();
        for (ISpecialSourceProvider provider : providers) {
            ISourceCap capability = provider.getSource().getSourceCapability();
            if (capability != null) usedStorages.add(capability.storageIdentity());
            usedPositions.add(provider.getCurrentPos());
        }
        for (ISpecialSourceProvider provider : nearby) {
            BlockPos pos = provider.getCurrentPos();
            ISourceCap capability = provider.getSource().getSourceCapability();
            if (!pos.equals(center) && !usedPositions.contains(pos) && (capability == null || usedStorages.add(capability.storageIdentity()))) {
                providers.add(provider);
                usedPositions.add(pos);
            }
        }
        return providers;
    }

    public static @Nullable ISourceCap sourceCapabilityAt(Level level, BlockPos origin, BlockPos position) {
        if (!level.isLoaded(position)) {
            return null;
        }
        Direction side = Direction.getApproximateNearest(origin.getX() - position.getX(), origin.getY() - position.getY(), origin.getZ() - position.getZ());
        ISourceCap capability = level.getCapability(CapabilityRegistry.SOURCE_CAPABILITY, position, side);
        if (capability == null) {
            capability = level.getCapability(CapabilityRegistry.SOURCE_CAPABILITY, position, null);
        }
        if (capability == null && level.getBlockEntity(position) instanceof AbstractSourceMachine machine) {
            return machine.getSourceCapability();
        }
        return capability;
    }

    private static List<ISpecialSourceProvider> findJars(BlockPos center, Level level, int range, Predicate<SourceJarTile> filter) {
        List<ISpecialSourceProvider> jars = new ArrayList<>();
        Set<BlockPos> columns = new HashSet<>();
        for (BlockPos pos : BlockPos.withinManhattan(center, range, range, range)) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof LargeSourceJar) {
                var core = LargeSourceJarTile.coreAt(level, LargeSourceJar.corePos(state, pos));
                if (core != null && columns.add(core.columnOrigin()) && filter.test(core)) {
                    jars.add(new SourceProvider(core, pos.immutable()));
                }
            } else if (level.getBlockEntity(pos) instanceof SourceJarTile jar && filter.test(jar)) {
                jars.add(new SourceProvider(jar, pos.immutable()));
            }
        }
        return jars;
    }

    /**
     * @deprecated Use {@link SourceUtil#takeSourceMultiple}
     * @param pos Position around which to find source providers
     * @param level Level to find source providers in
     * @param range Range to check around `pos`
     * @param source How much source to extract
     * @return Provider that was extracted from, or null if none had enough source.
     */
    @Deprecated(forRemoval = true)
    public static @Nullable ISpecialSourceProvider takeSource(BlockPos pos, Level level, int range, int source){
        List<ISpecialSourceProvider> providers = canTakeSource(pos, level, range);
        for(ISpecialSourceProvider provider : providers){
            ISourceTile tile = provider.getSource();
            long available = tile.getSourceLong();
            if (available >= source) {
                long taken = extract(tile, source, available);
                if (taken == source) {
                    return provider;
                }
                refund(tile, taken);
            }
        }
        return null;
    }

    /**
     * @param pos Position around which to find source providers
     * @param level Level to find source providers in
     * @param range Range to check around `pos`
     * @param source How much source to extract
     * @return List of all the providers extracted from, or null if there was not enough total source.
     */
    public static @Nullable List<ISpecialSourceProvider> takeSourceMultiple(BlockPos pos, Level level, int range, int source) {
        List<ISpecialSourceProvider> providers = canTakeSource(pos, level, range);
        for (ISpecialSourceProvider provider : providers) {
            if (provider.getSource() instanceof CreativeSourceJarTile) {
                return List.of(provider);
            }
        }
        Map<ISpecialSourceProvider, Long> takenFrom = new LinkedHashMap<>();
        long needed = source;
        for (ISpecialSourceProvider provider : providers) {
            if (needed <= 0) break;
            ISourceTile tile = provider.getSource();
            long initial = tile.getSourceLong();
            long extracted = extract(tile, Math.min(needed, initial), initial);
            if (extracted > 0) {
                needed -= extracted;
                takenFrom.put(provider, extracted);
            }
        }
        if (needed > 0) {
            takenFrom.forEach((provider, amount) -> refund(provider.getSource(), amount));
            return null;
        }
        return new ArrayList<>(takenFrom.keySet());
    }

    private static long extract(ISourceTile tile, long amount, long initial) {
        ISourceCap capability = tile.getSourceCapability();
        return capability == null ? initial - tile.removeSourceLong(amount) : capability.extractSource(amount, false);
    }

    private static void refund(ISourceTile tile, long amount) {
        if (amount <= 0 || tile instanceof CreativeSourceJarTile) {
            return;
        }
        ISourceCap capability = tile.getSourceCapability();
        if (capability == null) {
            tile.addSourceLong(amount);
        } else {
            capability.refundSource(amount);
        }
    }
    /**
     * @deprecated Use {@link SourceUtil#takeSourceMultipleWithParticles(BlockPos, Level, int, int)}
     * @param pos Position around which to find source providers
     * @param level Level to find source providers in
     * @param range Range to check around `pos`
     * @param source How much source to extract
     * @return Provider that was extracted from, or null if none had enough source.
     */
    @Deprecated(forRemoval = true)
    public static @Nullable ISpecialSourceProvider takeSourceWithParticles(BlockPos pos, Level level, int range, int source){
        return takeSourceWithParticles(pos, pos, level, range, source);
    }

    /**
     * @param pos Position around which to find source providers
     * @param level Level to find source providers in
     * @param range Range to check around `pos`
     * @param source How much source to extract
     * @return List of all the providers extracted from, or null if there was not enough total source.
     */
    public static @Nullable List<ISpecialSourceProvider> takeSourceMultipleWithParticles(BlockPos pos, Level level, int range, int source){
        return takeSourceMultipleWithParticles(pos, pos, level, range, source);
    }

    /**
     * @deprecated Use {@link SourceUtil#takeSourceMultipleWithParticles(BlockPos, BlockPos, Level, int, int)}
     * @param pos Position around which to find source providers
     * @param level Level to find source providers in
     * @param range Range to check around `pos`
     * @param source How much source to extract
     * @return Provider that was extracted from, or null if none had enough source.
     */
    @Deprecated(forRemoval = true)
    public static @Nullable ISpecialSourceProvider takeSourceWithParticles(BlockPos pos, BlockPos particlesTo, Level level, int range, int source){
        ISpecialSourceProvider result = takeSource(pos, level, range, source);
        if(result != null && level instanceof ServerLevel serverLevel){
            EntityFollowProjectile.spawn(serverLevel, result.getCurrentPos(), particlesTo);
        }
        return result;
    }

    /**
     * @param pos Position around which to find source providers
     * @param level Level to find source providers in
     * @param range Range to check around `pos`
     * @param source How much source to extract
     * @return List of all the providers extracted from, or null if there was not enough total source.
     */
    public static @Nullable List<ISpecialSourceProvider> takeSourceMultipleWithParticles(BlockPos pos, BlockPos particlesTo, Level level, int range, int source){
        List<ISpecialSourceProvider> result = takeSourceMultiple(pos, level, range, source);
        if(result != null && level instanceof ServerLevel serverLevel){
            for (ISpecialSourceProvider provider : result) {
                EntityFollowProjectile.spawn(serverLevel, provider.getCurrentPos(), particlesTo);
            }
        }
        return result;
    }

    /**
     * Searches for nearby mana jars that have enough mana.
     * Returns the position where the source was taken, or null if none were found.
     */
    public static boolean hasSourceNearby(BlockPos pos, Level world, int range, int source) {
        return canTakeSource(pos, world, range).stream().anyMatch(provider -> provider.getSource().getSourceLong() >= source);
    }
}
