package com.hollingsworth.arsnouveau.common.spell;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = ArsNouveau.MODID)
public final class TurretBreakDrops {
    private static final ThreadLocal<TurretBreakDrops> ACTIVE = new ThreadLocal<>();

    private final ServerLevel level;
    private final List<ItemEntity> drops = new ArrayList<>();

    private TurretBreakDrops(ServerLevel level) {
        this.level = level;
    }

    public static void collect(ServerLevel level, Runnable breakBlocks) {
        TurretBreakDrops previous = ACTIVE.get();
        TurretBreakDrops collection = new TurretBreakDrops(level);
        ACTIVE.set(collection);
        try {
            breakBlocks.run();
        } finally {
            ACTIVE.remove();
            try {
                collection.release();
            } finally {
                if (previous != null) {
                    ACTIVE.set(previous);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void captureItem(EntityJoinLevelEvent event) {
        TurretBreakDrops active = ACTIVE.get();
        if (active == null || event.getLevel() != active.level || event.loadedFromDisk()) {
            return;
        }
        if (event.getEntity() instanceof ItemEntity item && item.getClass() == ItemEntity.class && !item.getItem().isEmpty()) {
            active.drops.add(item);
            event.setCanceled(true);
        }
    }

    private void release() {
        if (drops.isEmpty()) {
            return;
        }

        List<ItemStack> stacks = new ArrayList<>();
        Vec3 total = Vec3.ZERO;
        for (ItemEntity drop : drops) {
            total = total.add(Vec3.atCenterOf(drop.blockPosition()));
            merge(stacks, drop.getItem().copy());
        }
        Vec3 average = total.scale(1.0 / drops.size());
        BlockPos center = drops.getFirst().blockPosition();
        for (ItemEntity drop : drops) {
            BlockPos candidate = drop.blockPosition();
            if (Vec3.atCenterOf(candidate).distanceToSqr(average) < Vec3.atCenterOf(center).distanceToSqr(average)) {
                center = candidate;
            }
        }

        Vec3 location = Vec3.atCenterOf(center);
        for (ItemStack stack : stacks) {
            ItemEntity item = new ItemEntity(level, location.x, location.y, location.z, stack);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
    }

    private static void merge(List<ItemStack> stacks, ItemStack remaining) {
        for (ItemStack stack : stacks) {
            if (!ItemStack.isSameItemSameComponents(stack, remaining)) {
                continue;
            }
            int moved = Math.min(stack.getMaxStackSize() - stack.getCount(), remaining.getCount());
            stack.grow(moved);
            remaining.shrink(moved);
            if (remaining.isEmpty()) {
                return;
            }
        }
        while (!remaining.isEmpty()) {
            stacks.add(remaining.split(remaining.getMaxStackSize()));
        }
    }
}
