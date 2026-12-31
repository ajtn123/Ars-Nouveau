package com.hollingsworth.arsnouveau.client.gui.buttons;

import com.hollingsworth.arsnouveau.api.familiar.AbstractFamiliarHolder;
import com.hollingsworth.arsnouveau.client.gui.utils.RenderUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class FamiliarButton extends ANButton {

    public AbstractFamiliarHolder familiarHolder;

    public FamiliarButton(int x, int y, AbstractFamiliarHolder familiar, OnPress onPress) {
        super(x, y, 16, 16,  onPress);
        this.x = x;
        this.y = y;
        this.width = 16;
        this.height = 16;
        this.familiarHolder = familiar;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        RenderUtils.drawItemAsIcon(familiarHolder.getOutputItem(), graphics, x, y, 16, false);
    }

    @Override
    public void getTooltip(List<Component> tip) {
        tip.add(familiarHolder.getLangName());
        if (Minecraft.getInstance().hasShiftDown()) {
            tip.add(familiarHolder.getLangDescription().copy().withStyle(ChatFormatting.GRAY));
        } else {
            tip.add(Component.translatable("tooltip.ars_nouveau.hold_shift", Minecraft.getInstance().options.keyShift.getKey().getDisplayName()).withStyle(ChatFormatting.GRAY));
        }
    }
}