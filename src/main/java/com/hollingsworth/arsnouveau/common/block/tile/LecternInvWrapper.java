package com.hollingsworth.arsnouveau.common.block.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

public final class LecternInvWrapper extends CombinedResourceHandler<ItemResource> {
    public static final int DENIED = -1;

    private final List<LinkedInventory> inventories;
    private final InsertionListener onInsertion;

    public LecternInvWrapper(List<LinkedInventory> inventories, InsertionListener onInsertion) {
        super(inventories.stream().map(LinkedInventory::handler).toList());
        this.inventories = List.copyOf(inventories);
        this.onInsertion = onInsertion;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        LinkedInventory inventory = inventories.get(getHandlerIndex(index));
        return resource.isEmpty() || (inventory.priority().applyAsInt(resource.toStack()) > DENIED
                && super.isValid(index, resource));
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || !isValid(index, resource)) {
            return 0;
        }
        int inserted = super.insert(index, resource, amount, transaction);
        if (inserted > 0) {
            onInsertion.accept(inventories.get(getHandlerIndex(index)).pos(), resource.toStack(inserted), transaction);
        }
        return inserted;
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0) {
            return 0;
        }
        ItemStack stack = resource.toStack();
        List<RankedInventory> destinations = inventories.stream()
                .map(inventory -> new RankedInventory(inventory, inventory.priority().applyAsInt(stack)))
                .filter(destination -> destination.priority() > DENIED)
                .sorted(Comparator.comparingInt(RankedInventory::priority).reversed())
                .toList();
        int inserted = 0;
        for (RankedInventory destination : destinations) {
            LinkedInventory inventory = destination.inventory();
            int accepted = ResourceHandlerUtil.insertStacking(inventory.handler(), resource, amount - inserted, transaction);
            if (accepted > 0) {
                onInsertion.accept(inventory.pos(), resource.toStack(accepted), transaction);
                inserted += accepted;
            }
            if (inserted == amount) {
                break;
            }
        }
        return inserted;
    }

    public record LinkedInventory(BlockPos pos, ResourceHandler<ItemResource> handler, ToIntFunction<ItemStack> priority) {
    }

    @FunctionalInterface
    public interface InsertionListener {
        void accept(BlockPos pos, ItemStack stack, TransactionContext transaction);
    }

    private record RankedInventory(LinkedInventory inventory, int priority) {
    }
}
