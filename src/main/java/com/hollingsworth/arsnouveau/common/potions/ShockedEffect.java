package com.hollingsworth.arsnouveau.common.potions;

import com.hollingsworth.arsnouveau.api.util.EquipmentUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ShockedEffect extends MobEffect {

    public ShockedEffect() {
        super(MobEffectCategory.HARMFUL, 2039587);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int pDuration, int pAmplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        int multiplier = EquipmentUtil.countEnergyItems(entity);
        if (multiplier > 0) {
            entity.hurtServer(level, level.damageSources().lightningBolt(), 20 * multiplier * (amplifier + 1));
        }
        return true;
    }
}
