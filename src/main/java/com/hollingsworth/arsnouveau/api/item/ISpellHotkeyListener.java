package com.hollingsworth.arsnouveau.api.item;

import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractCaster;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface ISpellHotkeyListener {

    default void onNextKeyPressed(ItemStack stack, ServerPlayer player) {
        AbstractCaster<?> iSpellCaster = SpellCasterRegistry.from(stack);
        iSpellCaster.setNextSlot().saveToStack(stack);
    }

    default void onPreviousKeyPressed(ItemStack stack, ServerPlayer player) {
        AbstractCaster<?> iSpellCaster = SpellCasterRegistry.from(stack);
        iSpellCaster.setPreviousSlot().saveToStack(stack);
    }

    /** Return true when this hand handled the shortcut, even if casting itself failed. */
    default boolean onQuickCast(ItemStack stack, ServerPlayer player, InteractionHand hand, int slot) {
        return false;
    }

    default void onOpenBookMenuKeyPressed(ItemStack stack, Player player) {
    }
}
