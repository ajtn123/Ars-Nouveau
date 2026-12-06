package com.hollingsworth.arsnouveau.client.gui;

import com.hollingsworth.arsnouveau.api.documentation.DocAssets;
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class SearchBar extends NoShadowTextField {

    public SearchBar(Font font, int x, int y) {
        super(font, x + 9, y, DocAssets.SEARCH_PAPER.width() - 9, DocAssets.SEARCH_PAPER.height(), Component.empty());
        setBordered(false);
        setTextColor(12694931);
        setSuggestion(Component.translatable("ars_nouveau.spell_book_gui.search").getString());
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        DocClientUtils.blit(graphics, DocAssets.SEARCH_PAPER, getX() - 9, getY());
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTicks);
    }
}
