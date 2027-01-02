package com.hollingsworth.arsnouveau.api.util;

import com.hollingsworth.arsnouveau.api.item.inv.FilterableItemHandler;
import com.hollingsworth.arsnouveau.common.items.ItemScroll;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class InvUtil {
    /** Returns the remainder, just like the single-slot ItemUtil insertion methods. */
    public static ItemStack insertStacked(ResourceHandler<ItemResource> handler, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        try (var tx = Transaction.openRoot()) {
            int inserted = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) tx.commit();
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }

    /** Extract at most one ordinary stack, even from bulk storage with oversized slots. */
    public static ItemStack extract(ResourceHandler<ItemResource> handler, int slot, int amount, boolean simulate) {
        if (amount <= 0) return ItemStack.EMPTY;
        var resource = handler.getResource(slot);
        if (resource.isEmpty()) return ItemStack.EMPTY;
        try (var tx = Transaction.openRoot()) {
            int extracted = handler.extract(slot, resource, Math.min(amount, resource.getMaxStackSize()), tx);
            if (!simulate) tx.commit();
            return resource.toStack(extracted);
        }
    }

    public static List<FilterableItemHandler> adjacentInventories(Level level, BlockPos pos){
        List<FilterableItemHandler> inventories = new ArrayList<>();
        for (Direction d : Direction.values()) {
            BlockPos relativePos = pos.relative(d);
            // TODO: Disentangle inventory handling from block entities due to new capabilities system
            BlockEntity adjacentInvTile = level.getBlockEntity(relativePos);
            if (adjacentInvTile == null || adjacentInvTile.isRemoved())
                continue;

            var handler = level.getCapability(Capabilities.Item.BLOCK, relativePos, level.getBlockState(relativePos), adjacentInvTile, d.getOpposite());
            if(handler == null)
                continue;
            inventories.add(new FilterableItemHandler(handler, filtersOnTile(adjacentInvTile, handler)));
        }
        return inventories;
    }

    public static List<Function<ItemStack, ItemScroll.SortPref>> filtersOnTile(@Nullable BlockEntity thisTile){
        if (thisTile == null || thisTile.isRemoved() || thisTile.getLevel() == null) {
            return new ArrayList<>();
        }
        var handler = thisTile.getLevel().getCapability(Capabilities.Item.BLOCK, thisTile.getBlockPos(), null);
        return handler == null ? new ArrayList<>() : filtersOnTile(thisTile, handler);
    }

    public static List<Function<ItemStack, ItemScroll.SortPref>> filtersOnTile(BlockEntity tile, ResourceHandler<ItemResource> inventory) {
        return filtersOnBlock(tile.getLevel(), tile.getBlockPos(), inventory);
    }

    public static List<Function<ItemStack, ItemScroll.SortPref>> filtersOnBlock(
            Level level, BlockPos pos, ResourceHandler<ItemResource> inventory) {
        List<Function<ItemStack, ItemScroll.SortPref>> filters = new ArrayList<>();

        // Get all item frames attached to the tile
        for (ItemFrame i : level.getEntitiesOfClass(ItemFrame.class, new AABB(pos).inflate(1))) {
            // Check if these frames are attached to the tile
            ItemStack stackInFrame = i.getItem();
            if (!i.blockPosition().relative(i.getDirection().getOpposite()).equals(pos) || stackInFrame.isEmpty()) {
                continue;
            }

            if (stackInFrame.getItem() instanceof ItemScroll scrollItem) {
                filters.add(stackToStore -> scrollItem.getSortPref(stackToStore, stackInFrame, inventory));
            } else {
                filters.add(stackToStore -> stackToStore.getItem() == stackInFrame.getItem() ? ItemScroll.SortPref.HIGHEST : ItemScroll.SortPref.INVALID);
            }
        }

        return filters;
    }

    public static List<FilterableItemHandler> fromPlayer(Player player){
        List<FilterableItemHandler> list = new ArrayList<>();
        list.add(new FilterableItemHandler(PlayerInventoryWrapper.of(player).getMainSlots(), new ArrayList<>()));
        return list;
    }
}
