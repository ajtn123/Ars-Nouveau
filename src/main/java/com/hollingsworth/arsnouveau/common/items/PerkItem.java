package com.hollingsworth.arsnouveau.common.items;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.component.TooltipDisplay;
import com.hollingsworth.arsnouveau.api.perk.IPerk;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PerkItem extends ModItem {

    public IPerk perk;

    public PerkItem(Properties properties) {
        super(properties);
    }

    public PerkItem(IPerk perk) {
        super(ItemsRegistry.itemProperties(perk.getRegistryName()));
        this.perk = perk;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack pStack) {
        return Component.literal(perk.getName());
    }

    @Override
    public void appendItemDetails(@NotNull ItemStack stack, @NotNull TooltipContext context,
            @NotNull TooltipDisplay display, Consumer<Component> lines, @NotNull TooltipFlag flagIn) {
        if (perk == null)
            return;

        if (InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), Minecraft.getInstance().options.keyShift.getKey().getValue())) {
            lines.accept(Component.translatable(perk.getDescriptionKey()).withStyle(ChatFormatting.GRAY));
        } else {
            lines.accept(Component.translatable("tooltip.ars_nouveau.hold_shift", Minecraft.getInstance().options.keyShift.getKey().getDisplayName()).withStyle(ChatFormatting.GRAY));
        }
    }
}
