package com.hollingsworth.arsnouveau.common.spell.effect;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.api.util.ANExplosion;
import com.hollingsworth.arsnouveau.common.lib.GlyphLib;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAOE;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAmplify;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentDampen;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentExtract;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class EffectExplosion extends AbstractEffect implements IDamageEffect {
    public static EffectExplosion INSTANCE = new EffectExplosion();

    private EffectExplosion() {
        super(GlyphLib.EffectExplosionID, "Explosion");
    }

    @Override
    public void onResolve(HitResult rayTraceResult, Level world, @Nullable LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        if (!(world instanceof ServerLevel server)) {
            return;
        }
        Vec3 vec = safelyGetHitPos(rayTraceResult);
        double intensity = BASE.get() + AMP_VALUE.get() * spellStats.getAmpMultiplier() + AOE_BONUS.get() * spellStats.getAoeMultiplier();
        int dampen = spellStats.getBuffCount(AugmentDampen.INSTANCE);
        intensity -= 0.5 * dampen;

        Explosion.BlockInteraction mode = spellStats.hasBuff(AugmentExtract.INSTANCE) ? Explosion.BlockInteraction.DESTROY : Explosion.BlockInteraction.DESTROY_WITH_DECAY;
        if (intensity > 0) {
            explode(server, shooter, null, null, vec, (float) intensity, false, mode, spellStats.getAmpMultiplier());
        }
    }

    public Explosion explode(ServerLevel world, @Nullable Entity caster, @Nullable DamageSource source,
                             @Nullable ExplosionDamageCalculator calculator, Vec3 center, float radius, boolean fire,
                             Explosion.BlockInteraction mode, double amplifier) {
        float damageLimit = (float) (DAMAGE.get() + amplifier * AMP_DAMAGE.get());
        ANExplosion explosion = new ANExplosion(world, caster, source, calculator, center, radius, fire, mode, damageLimit);
        if (EventHooks.onExplosionStart(world, explosion)) {
            return explosion;
        }

        int affectedBlocks = explosion.explode();
        var particle = explosion.isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER;
        for (ServerPlayer player : world.players()) {
            if (player.distanceToSqr(center) < 4096.0) {
                Optional<Vec3> knockback = Optional.ofNullable(explosion.getHitPlayers().get(player));
                player.connection.send(new ClientboundExplodePacket(center, radius, affectedBlocks, knockback, particle,
                        SoundEvents.GENERIC_EXPLODE, WeightedList.of()));
            }
        }

        return explosion;
    }

    public ModConfigSpec.DoubleValue BASE;
    public ModConfigSpec.DoubleValue AOE_BONUS;
    public ModConfigSpec.DoubleValue AMP_DAMAGE;

    @Override
    public void buildConfig(ModConfigSpec.Builder builder) {
        super.buildConfig(builder);
        addAmpConfig(builder, 0.5);
        BASE = builder.comment("Explosion base intensity").defineInRange("base", 0.75, 0.0, 100);
        AOE_BONUS = builder.comment("AOE intensity bonus").defineInRange("aoe_bonus", 1.5, 0.0, 100);
        addDamageConfig(builder, 6.0);
        AMP_DAMAGE = builder.comment("Additional damage per amplify").defineInRange("amp_damage", 2.5, 0.0, Integer.MAX_VALUE);
    }

    @Override
    public int getDefaultManaCost() {
        return 200;
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.TWO;
    }

   @NotNull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(
                AugmentAmplify.INSTANCE, AugmentDampen.INSTANCE,
                AugmentAOE.INSTANCE,
                AugmentExtract.INSTANCE
        );
    }

    @Override
    protected void addDefaultAugmentLimits(Map<Identifier, Integer> defaults) {
        defaults.put(AugmentAmplify.INSTANCE.getRegistryName(), 2);
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        map.put(AugmentAOE.INSTANCE, "Increases the size of the explosion.");
        map.put(AugmentExtract.INSTANCE, "Drops all blocks instead of destroying them.");
        map.put(AugmentDampen.INSTANCE, "Reduces the size of the explosion and damage.");
    }

    @Override
    public String getBookDescription() {
        return "Causes an explosion at the location. Amplify increases the damage and size by a small amount, while AOE will increase the size of the explosion by a large amount, but not damage.";
    }

   @NotNull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.ELEMENTAL_FIRE);
    }
}
