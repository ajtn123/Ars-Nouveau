package com.hollingsworth.arsnouveau.api.item.inv;

import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

/**
 * References a slot in an inventory.
 */
public class SlotReference {
    protected ResourceHandler<ItemResource> handler;
    protected int slot;

    public SlotReference(ResourceHandler<ItemResource> handler, int slot){
        this.handler = handler;
        this.slot = slot;
    }

    public static SlotReference empty(){
        return new SlotReference(null, -1);
    }

    public boolean isEmpty(){
        return handler == null || slot < 0;
    }

    public @Nullable ResourceHandler<ItemResource> getHandler(){
        return handler;
    }

    public ItemStack peek() {
        return isEmpty() ? ItemStack.EMPTY : ItemUtil.getStack(handler, slot);
    }

    public int getSlot(){
        return slot;
    }
}
