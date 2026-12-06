// Adapted from BaileyH's Nuggets 1.1.0.48 GUI helpers (CC0-1.0).
package com.hollingsworth.arsnouveau.client.gui.documentation.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class NuggetMultilLineLabel {
    private final Font font;
    private final Component text;
    private final int maxWidth;
    private Language language;
    private List<FormattedCharSequence> lines;

    private NuggetMultilLineLabel(Font font, Component text, int maxWidth) {
        this.font = font;
        this.text = text;
        this.maxWidth = maxWidth;
    }

    public static NuggetMultilLineLabel create(Font font, Component text, int maxWidth) {
        return new NuggetMultilLineLabel(font, text, maxWidth);
    }

    public int getLineCount() {
        return lines().size();
    }

    public void renderCenteredNoShadow(GuiGraphicsExtractor graphics, int x, int y, int lineHeight, int color) {
        for (FormattedCharSequence line : lines()) {
            graphics.text(font, line, x - font.width(line) / 2, y, ARGB.opaque(color), false);
            y += lineHeight;
        }
    }

    public void renderLeftAlignedNoShadow(GuiGraphicsExtractor graphics, int x, int y, int lineHeight, int color) {
        for (FormattedCharSequence line : lines()) {
            graphics.text(font, line, x, y, ARGB.opaque(color), false);
            y += lineHeight;
        }
    }

    private List<FormattedCharSequence> lines() {
        if (lines == null || language != Language.getInstance()) {
            language = Language.getInstance();
            lines = font.split(text, maxWidth);
        }
        return lines;
    }
}
