package com.hollingsworth.arsnouveau.client.gui.documentation;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.documentation.entry.DocEntry;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.NuggetImageButton;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.GuiHelpers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class DocEntryButton extends NuggetImageButton {
    public static Identifier image = ArsNouveau.prefix("textures/gui/documentation/doc_button_chapter.png");
    public DocEntry docEntry;
    public ItemStack renderStack;
    public Component title;


    public DocEntryButton(int x, int y, DocEntry docEntry, ItemStack renderStack, Component display, OnPress onPress) {
        super(x, y, 118, 14, image, onPress);
        this.docEntry = docEntry;
        this.renderStack = renderStack;
        this.title = display;
    }

    public DocEntryButton(int x, int y, DocEntry docEntry, OnPress onPress) {
        this(x, y, docEntry, docEntry.renderStack(), docEntry.entryTitle(), onPress);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.extractContents(graphics, pMouseX, pMouseY, pPartialTick);
        GuiHelpers.drawItemAsIcon(renderStack, graphics, x - 1, y - 1 , 10, false);
        DocClientUtils.drawStringScaled(graphics, title, x + 14, y + 4, 0, 0.8f, false);
    }
}
