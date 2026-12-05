package com.hollingsworth.arsnouveau.client;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

@EventBusSubscriber(modid = ArsNouveau.MODID, value = Dist.CLIENT)
public final class RecipeSync {
    private RecipeSync() {
    }

    @SubscribeEvent
    public static void receiveRecipes(RecipesReceivedEvent event) {
        RecipeLookup.setClientRecipes(event.getRecipeMap());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        RecipeLookup.setClientRecipes(RecipeMap.EMPTY);
    }
}
