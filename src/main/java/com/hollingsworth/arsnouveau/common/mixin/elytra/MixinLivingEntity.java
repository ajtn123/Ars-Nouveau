package com.hollingsworth.arsnouveau.common.mixin.elytra;

import com.hollingsworth.arsnouveau.common.spell.effect.EffectGlide;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {
    @Inject(method = "canGlide", at = @At("RETURN"), cancellable = true)
    private void arsNouveau$allowMagicalGliding(CallbackInfoReturnable<Boolean> result) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!result.getReturnValueZ() && !entity.onGround() && !entity.isPassenger()
                && !entity.hasEffect(MobEffects.LEVITATION) && EffectGlide.canGlide(entity)) {
            result.setReturnValue(true);
        }
    }

    @Inject(method = "updateFallFlying", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Util;getRandom(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/lang/Object;"),
            cancellable = true)
    private void arsNouveau$skipDurabilityWithoutGlider(CallbackInfo callback, @Local List<EquipmentSlot> slots) {
        if (slots.isEmpty()) {
            ((LivingEntity) (Object) this).gameEvent(GameEvent.ELYTRA_GLIDE);
            callback.cancel();
        }
    }
}
