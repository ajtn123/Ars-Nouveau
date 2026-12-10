package com.hollingsworth.arsnouveau.common.mixin.remote;

import com.hollingsworth.arsnouveau.common.util.RemoteMenuAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class RemoteMenuDistanceMixin {
    @Inject(method = "distanceToSqr(DDD)D", at = @At("HEAD"), cancellable = true)
    private void ars_nouveau$remoteDistance(double x, double y, double z, CallbackInfoReturnable<Double> callback) {
        Vec3 origin = RemoteMenuAccess.positionFor((Entity) (Object) this);
        if (origin != null) {
            callback.setReturnValue(origin.distanceToSqr(x, y, z));
        }
    }

    @Inject(method = "distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D", at = @At("HEAD"), cancellable = true)
    private void ars_nouveau$remoteVectorDistance(Vec3 target, CallbackInfoReturnable<Double> callback) {
        Vec3 origin = RemoteMenuAccess.positionFor((Entity) (Object) this);
        if (origin != null) {
            callback.setReturnValue(origin.distanceToSqr(target));
        }
    }
}
