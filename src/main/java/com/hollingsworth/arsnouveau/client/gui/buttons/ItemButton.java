package com.hollingsworth.arsnouveau.client.gui.buttons;

import com.hollingsworth.arsnouveau.client.gui.documentation.widget.GuiHelpers;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.gui.GuiUtils;
import com.hollingsworth.arsnouveau.client.gui.book.GlyphUnlockMenu;
import com.hollingsworth.arsnouveau.client.gui.utils.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.client.ClientHooks;

import java.util.ArrayList;
import java.util.List;

public class ItemButton extends GuiImageButton {
    public Ingredient ingredient = Ingredient.of();
    public GlyphUnlockMenu parent;
    public ItemButton(GlyphUnlockMenu parent, int x, int y) {
        super(x, y, 0, 0, 22, 20, 22, 20, "textures/gui/spell_glyph_slot.png", (b) -> {});
        this.parent = parent;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        var stacks = ingredient == null ? java.util.List.<ItemStack>of() : GuiHelpers.ingredientStacks(ingredient);
        if (!stacks.isEmpty()) {
            ItemStack stack = stacks.get((ClientInfo.ticksInGame / 20) % stacks.size());
            if (GuiUtils.isMouseInRelativeRange(pMouseX, pMouseY, x, y, width, height)) {
                Font font = Minecraft.getInstance().font;
                List<ClientTooltipComponent> components = new ArrayList<>(ClientHooks.gatherTooltipComponents(ItemStack.EMPTY, Screen.getTooltipFromItem(Minecraft.getInstance(), stack), pMouseX, width, height, font));
                parent.renderTooltipInternal(graphics, components, pMouseX, pMouseY);
            }
            RenderUtils.drawItemAsIcon(stack, graphics, x + 3, y + 2, 16, false);
        }
        super.extractContents(graphics, pMouseX, pMouseY, pPartialTick);
    }
}
