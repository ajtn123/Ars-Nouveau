package com.hollingsworth.arsnouveau.client.gui.buttons;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;

import java.util.function.Supplier;

public class CreateSpellButton extends GuiImageButton {

    public Supplier<Boolean> shouldRenderRed;

    public CreateSpellButton(int x, int y, Button.OnPress onPress, Supplier<Boolean> renderRed) {
        super(x, y, 0, 0, 50, 12, 50, 12, "textures/gui/create_icon.png", onPress);
        this.shouldRenderRed = renderRed;
    }

    @Override
    protected int imageColor() {
        return shouldRenderRed.get() ? 0xffffb3b3 : super.imageColor();
    }
}
