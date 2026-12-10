package com.hollingsworth.arsnouveau.api.util;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import java.util.List;

public final class EquipmentUtil {
    private EquipmentUtil() {}

    public static List<ItemStack> armorItems(LivingEntity entity) {
        return List.of(entity.getItemBySlot(EquipmentSlot.FEET), entity.getItemBySlot(EquipmentSlot.LEGS),
                entity.getItemBySlot(EquipmentSlot.CHEST), entity.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static List<ItemStack> standardEquipment(LivingEntity entity) {
        return List.of(entity.getMainHandItem(), entity.getOffhandItem(), entity.getItemBySlot(EquipmentSlot.FEET),
                entity.getItemBySlot(EquipmentSlot.LEGS), entity.getItemBySlot(EquipmentSlot.CHEST), entity.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static int countEnergyItems(LivingEntity entity) {
        int count = 0;
        for (ItemStack stack : armorItems(entity)) {
            count += hasEnergy(stack) ? 1 : 0;
        }
        count += hasEnergy(entity.getMainHandItem()) ? 1 : 0;
        return count + (hasEnergy(entity.getOffhandItem()) ? 1 : 0);
    }

    private static boolean hasEnergy(ItemStack stack) {
        return !stack.isEmpty() && ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM) != null;
    }
}
