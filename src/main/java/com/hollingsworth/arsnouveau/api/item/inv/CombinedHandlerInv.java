package com.hollingsworth.arsnouveau.api.item.inv;

import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/** A single slot range over several item handlers, sharing the caller's transfer transaction. */
public class CombinedHandlerInv extends CombinedResourceHandler<ItemResource> {
    @SafeVarargs
    public CombinedHandlerInv(ResourceHandler<ItemResource>... handlers) {
        super(handlers);
    }
}
