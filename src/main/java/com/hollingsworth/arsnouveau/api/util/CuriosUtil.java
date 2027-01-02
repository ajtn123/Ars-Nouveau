package com.hollingsworth.arsnouveau.api.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class CuriosUtil {

    /** Visit the same slots as Curios' equipment view, including inactive and empty slots, in inventory order. */
    public static List<ItemStack> getAllWornItems(@NotNull LivingEntity living) {
        var inventory = CuriosApi.getCuriosInventory(living);
        if (inventory.isEmpty()) return List.of();

        List<ItemStack> items = new ArrayList<>();
        for (var group : inventory.get().getCurios().values()) {
            var stacks = group.getStacks();
            for (int slot = 0; slot < stacks.getSlots(); slot++) {
                items.add(stacks.getStackInSlot(slot));
            }
        }
        return items;
    }

    public static boolean hasItem(@Nullable LivingEntity entity, ItemStack stack) {
        if (entity == null) return false;
        for (var item : getAllWornItems(entity)) {
            if (ItemStack.isSameItem(stack, item)) return true;
        }
        return false;
    }

    public static boolean hasItem(LivingEntity entity, Item item) {
        return hasItem(entity, new ItemStack(item));
    }
}
