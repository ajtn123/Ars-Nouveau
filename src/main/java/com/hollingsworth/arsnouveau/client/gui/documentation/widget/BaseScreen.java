// Adapted from BaileyH's Nuggets 1.1.0.48 GUI helpers (CC0-1.0).
package com.hollingsworth.arsnouveau.client.gui.documentation.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BaseScreen extends Screen {
    protected int bookLeft;
    protected int bookTop;
    protected int bookRight;
    protected int bookBottom;
    private final int bookWidth;
    private final int bookHeight;
    private final Identifier background;
    private final Map<NestedWidgets, List<AbstractWidget>> nested = new IdentityHashMap<>();

    public BaseScreen(Component title, int bookWidth, int bookHeight, Identifier background) {
        super(title);
        this.bookWidth = bookWidth;
        this.bookHeight = bookHeight;
        this.background = background;
    }

    @Override
    public void init() {
        bookLeft = (width - bookWidth) / 2;
        bookTop = (height - bookHeight) / 2;
        bookRight = bookLeft + bookWidth;
        bookBottom = bookTop + bookHeight;
    }

    @Override
    protected void clearWidgets() {
        super.clearWidgets();
        nested.clear();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(bookLeft, bookTop);
        drawBackgroundElements(graphics, mouseX, mouseY, partialTick);
        pose.popMatrix();
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        List<Component> tooltip = new ArrayList<>();
        for (GuiEventListener child : children()) {
            if (child instanceof AbstractWidget widget && child instanceof ITooltipRenderer provider
                    && widget.visible && widget.isMouseOver(mouseX, mouseY)) {
                provider.gatherTooltips(graphics, mouseX, mouseY, tooltip);
            }
        }
        if (!tooltip.isEmpty()) {
            graphics.setTooltipForNextFrame(font, tooltip, Optional.ofNullable(getClientImageTooltip(mouseX, mouseY)), mouseX, mouseY);
        }
    }

    protected TooltipComponent getClientImageTooltip(int mouseX, int mouseY) {
        return null;
    }

    public void drawBackgroundElements(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, background, 0, 0, 0, 0, bookWidth, bookHeight, bookWidth, bookHeight);
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {}

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
        if (widget instanceof NestedWidgets parent) {
            List<AbstractWidget> before = new ArrayList<>();
            parent.addBeforeParent(before);
            before.forEach(super::addRenderableWidget);
            super.addRenderableWidget(widget);
            List<AbstractWidget> after = new ArrayList<>();
            parent.addAfterParent(after);
            after.forEach(super::addRenderableWidget);
            before.addAll(after);
            nested.put(parent, before);
            return widget;
        }
        return super.addRenderableWidget(widget);
    }

    @Override
    protected void removeWidget(GuiEventListener widget) {
        if (widget instanceof NestedWidgets parent) {
            var children = nested.remove(parent);
            if (children != null) {
                children.forEach(super::removeWidget);
            }
        }
        super.removeWidget(widget);
    }
}
