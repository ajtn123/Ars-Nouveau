package com.hollingsworth.arsnouveau.api.util;

import java.util.function.Predicate;
import com.hollingsworth.arsnouveau.common.block.tile.LargeSourceJarTile;
import com.hollingsworth.arsnouveau.common.block.LargeSourceJar;
import com.hollingsworth.arsnouveau.api.source.*;
import com.hollingsworth.arsnouveau.common.block.tile.CreativeSourceJarTile;
import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import com.hollingsworth.arsnouveau.common.entity.EntityFollowProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.*;

public class SourceUtil {

    public static List<ISpecialSourceProvider> canGiveSource(BlockPos pos, Level world, int range) {
        List<ISpecialSourceProvider> posList = findJars(pos, world, range, SourceJarTile::canAcceptSource);
        List<ISpecialSourceProvider> provider = SourceManager.INSTANCE.canGiveSourceNearby(pos, world, range);
        for(ISpecialSourceProvider p : provider){
            posList.add(new SourceProvider(p));
        }
        return posList;
    }

    public static List<ISpecialSourceProvider> canTakeSource(BlockPos pos, Level world, int range) {
        List<ISpecialSourceProvider> posList = findJars(pos, world, range, jar -> jar.getSourceLong() > 0);
        List<ISpecialSourceProvider> provider = SourceManager.INSTANCE.canTakeSourceNearby(pos, world, range);
        for(ISpecialSourceProvider p : provider){
            posList.add(new SourceProvider(p));
        }
        return posList;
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
            if(provider.getSource().getSourceLong() >= source){
                provider.getSource().removeSourceLong(source);
                return provider;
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
            long extracted = initial - tile.removeSourceLong(Math.min(needed, initial));
            if (extracted > 0) {
                needed -= extracted;
                takenFrom.put(provider, extracted);
            }
        }
        if (needed > 0) {
            takenFrom.forEach((provider, amount) -> provider.getSource().addSourceLong(amount));
            return null;
        }
        return new ArrayList<>(takenFrom.keySet());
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
