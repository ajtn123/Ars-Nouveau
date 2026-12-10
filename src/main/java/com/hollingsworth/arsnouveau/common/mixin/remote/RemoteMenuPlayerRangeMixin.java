package com.hollingsworth.arsnouveau.common.mixin.remote;

import com.hollingsworth.arsnouveau.common.util.RemoteMenuAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class RemoteMenuPlayerRangeMixin {
    @Inject(method = "isWithinBlockInteractionRange", at = @At("HEAD"), cancellable = true)
    private void ars_nouveau$remoteBlockRange(BlockPos pos, double buffer, CallbackInfoReturnable<Boolean> callback) {
        Player player = (Player) (Object) this;
        Vec3 origin = RemoteMenuAccess.positionFor(player);
        if (origin != null) {
            double range = player.blockInteractionRange() + buffer;
            callback.setReturnValue(new AABB(pos).distanceToSqr(origin) < range * range);
        }
    }
}
