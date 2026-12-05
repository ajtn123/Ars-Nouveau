package com.hollingsworth.arsnouveau.client.gui.radial_menu;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface DrawCallback<T> {
    void accept(T objectToBeDrawn, GuiGraphicsExtractor poseStack, int positionX, int positionY, int size, boolean renderTransparent);
}
