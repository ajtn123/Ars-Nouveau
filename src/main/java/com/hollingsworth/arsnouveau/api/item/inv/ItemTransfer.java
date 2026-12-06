package com.hollingsworth.arsnouveau.api.item.inv;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.function.Predicate;

public final class ItemTransfer {
    private ItemTransfer() {
    }

    public static int countExtractable(ResourceHandler<ItemResource> inventory, int slot, ItemResource resource, int limit) {
        if (resource.isEmpty() || limit <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            return inventory.extract(slot, resource, limit, transaction);
        }
    }

    public static ItemStack takeOne(ResourceHandler<ItemResource> inventory, int slot, ItemResource resource,
                                    Predicate<ItemStack> accept) {
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = resource.toStack();
        try (Transaction transaction = Transaction.openRoot()) {
            if (inventory.extract(slot, resource, 1, transaction) != 1 || !accept.test(taken)) {
                return ItemStack.EMPTY;
            }
            transaction.commit();
        }
        return taken;
    }
}
