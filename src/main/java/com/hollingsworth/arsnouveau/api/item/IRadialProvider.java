package com.hollingsworth.arsnouveau.api.item;

import com.hollingsworth.arsnouveau.client.registry.ModKeyBindings;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IRadialProvider {

    /**
     * The key press this radial provider responds to
     * @return the key code
     */

    default int forKey() {
        return ModKeyBindings.OPEN_RADIAL_HUD.getKey().getValue();
    }

    /**
     * When the key is clicked to open the menu
     */

    void onRadialKeyPressed(ItemStack stack, Player player);
}
