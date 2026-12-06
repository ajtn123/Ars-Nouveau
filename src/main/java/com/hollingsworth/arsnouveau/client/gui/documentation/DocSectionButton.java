package com.hollingsworth.arsnouveau.client.gui.documentation;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.NuggetImageButton;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.NuggetMultilLineLabel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class DocSectionButton extends NuggetImageButton {
    public static Identifier image = ArsNouveau.prefix("textures/gui/documentation/doc_button_section.png");
    public ItemStack renderItem;
    public Component title;
    private NuggetMultilLineLabel message;

    public DocSectionButton(int x, int y, Component title, ItemStack renderItem, OnPress onPress) {
        super(x, y, 118, 27, image, onPress);
        this.renderItem = renderItem;
        this.title = title;
        this.message = NuggetMultilLineLabel.create(Minecraft.getInstance().font, title, 98);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.extractContents(graphics, pMouseX, pMouseY, pPartialTick);
        graphics.item(renderItem, x + 3, y + 3);
        DocClientUtils.drawHeader(message, graphics, x + 68, y);
    }
}
