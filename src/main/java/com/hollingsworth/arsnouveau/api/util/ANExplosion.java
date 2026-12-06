package com.hollingsworth.arsnouveau.api.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ANExplosion extends ServerExplosion {
    public ANExplosion(ServerLevel level, @Nullable Entity source, @Nullable DamageSource damage,
                       @Nullable ExplosionDamageCalculator calculator, Vec3 center, float radius,
                       boolean fire, BlockInteraction mode, float damageLimit) {
        super(level, source, damage, new CappedDamage(calculator != null ? calculator : defaultCalculator(source),
                damageLimit), center, radius, fire, mode);
    }

    private static ExplosionDamageCalculator defaultCalculator(@Nullable Entity source) {
        return source == null ? new ExplosionDamageCalculator() : new EntityBasedExplosionDamageCalculator(source);
    }

    private static class CappedDamage extends ExplosionDamageCalculator {
        private final ExplosionDamageCalculator delegate;
        private final float limit;

        private CappedDamage(ExplosionDamageCalculator delegate, float limit) {
            this.delegate = delegate;
            this.limit = Math.max(0, limit);
        }

        @Override
        public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos,
                                                            BlockState block, FluidState fluid) {
            return delegate.getBlockExplosionResistance(explosion, level, pos, block, fluid);
        }

        @Override
        public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power) {
            return delegate.shouldBlockExplode(explosion, level, pos, state, power);
        }

        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return delegate.shouldDamageEntity(explosion, entity);
        }

        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return delegate.getKnockbackMultiplier(entity);
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity, float exposure) {
            float vanillaDamage = super.getEntityDamageAmount(explosion, entity, exposure);
            return Math.min(Math.max(0, (int) vanillaDamage), limit);
        }
    }
}
