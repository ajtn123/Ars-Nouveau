package com.hollingsworth.arsnouveau.api.item.inv;

import com.hollingsworth.arsnouveau.common.items.ItemScroll;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import java.util.List;
import java.util.function.Function;

public class StorageItemHandler extends FilterableItemHandler{
    public StorageItemHandler(ResourceHandler<ItemResource> handler) {
        super(handler);
    }

    public StorageItemHandler(ResourceHandler<ItemResource> handler, List<Function<ItemStack, ItemScroll.SortPref>> filters) {
        super(handler, filters);
    }

    @Override
    public InteractResult canExtract(ItemStack stack) {
        ItemScroll.SortPref pref = getHighestPreference(stack);
        return new InteractResult(pref, true);
    }
}
