package com.hollingsworth.arsnouveau.common.mixin.camera;

import com.hollingsworth.arsnouveau.common.entity.ScryerCamera;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Uses the position of a scrying camera to calculate the viewer's distance from a nearby broadcast.
 */
@Mixin(value = PlayerList.class, priority = 1100)
public class PlayerListMixin {
    @WrapOperation(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getX()D"))
    private double arsNouveau$listenerX(ServerPlayer player, Operation<Double> original) {
        return player.getCamera() instanceof ScryerCamera camera ? camera.getX() : original.call(player);
    }

    @WrapOperation(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getY()D"))
    private double arsNouveau$listenerY(ServerPlayer player, Operation<Double> original) {
        return player.getCamera() instanceof ScryerCamera camera ? camera.getY() : original.call(player);
    }

    @WrapOperation(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getZ()D"))
    private double arsNouveau$listenerZ(ServerPlayer player, Operation<Double> original) {
        return player.getCamera() instanceof ScryerCamera camera ? camera.getZ() : original.call(player);
    }
}
