// Adapted from BaileyH's Nuggets 1.1.0.48 GUI helpers (CC0-1.0).
package com.hollingsworth.arsnouveau.client.gui.documentation.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

public interface ITooltipRenderer {
    default void gatherTooltips(GuiGraphicsExtractor stack, int mouseX, int mouseY, List<Component> tooltip){
        gatherTooltips(tooltip);
    }

    void gatherTooltips(List<Component> tooltip);
}
