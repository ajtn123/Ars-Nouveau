package com.hollingsworth.arsnouveau.common.mixin.perks;

import com.hollingsworth.arsnouveau.setup.registry.ModPotions;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ClearAllStatusEffectsConsumeEffect.class)
public class StatusEffectCureMixin {
    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
    private boolean arsNouveau$keepSummoningSickness(LivingEntity entity, Operation<Boolean> removeAll) {
        if (!entity.hasEffect(ModPotions.SUMMONING_SICKNESS_EFFECT)) {
            return removeAll.call(entity);
        }
        if (entity.level().isClientSide()) return false;

        boolean removed = false;
        for (var effect : List.copyOf(entity.getActiveEffects())) {
            if (!effect.getEffect().is(ModPotions.SUMMONING_SICKNESS_EFFECT.getKey())) {
                removed |= entity.removeEffect(effect.getEffect());
            }
        }
        return removed;
    }
}
