package com.hollingsworth.arsnouveau.api.util;


import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

import static net.minecraft.SharedConstants.TICKS_PER_GAME_DAY;

public class MathUtil {

    /** The entity in view of {@code entity}. {@code range} limits the squared distance to it. */
    public static @Nullable EntityHitResult getLookedAtEntity(Entity entity, int range) {
        Vec3 from = entity.getEyePosition(1.0F);
        Vec3 path = entity.getViewVector(1.0F).scale(range);
        AABB area = entity.getBoundingBox().expandTowards(path).inflate(1.0D);
        return ProjectileUtil.getEntityHitResult(entity, from, from.add(path), area,
                EntitySelector.NO_SPECTATORS.and(EntitySelector.CAN_BE_PICKED), range);
    }

    public static long NIGHT_TIME = 13000L;
    public static long DAY_TIME = 1000L;

    public static long getNextDaysTime(Level world, long timeOfDay) {
        long dayTime = world.getOverworldClockTime();
        long newTime = dayTime + TICKS_PER_GAME_DAY;
        newTime -= newTime % TICKS_PER_GAME_DAY;
        return newTime + timeOfDay;
    }
}
