package com.hollingsworth.arsnouveau.api.documentation;

import net.minecraft.client.renderer.RenderPipelines;
import com.hollingsworth.arsnouveau.api.documentation.entry.DocEntry;
import com.hollingsworth.arsnouveau.api.registry.DocumentationRegistry;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.gui.GuiUtils;
import com.hollingsworth.arsnouveau.client.gui.documentation.IndexScreen;
import com.hollingsworth.arsnouveau.client.gui.documentation.PageHolderScreen;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.GuiHelpers;
import com.hollingsworth.arsnouveau.client.gui.documentation.widget.NuggetMultilLineLabel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;

public class DocClientUtils {

    public static void openBook(){
        if(DocPlayerData.previousScreen != null){
            Minecraft.getInstance().setScreen(DocPlayerData.previousScreen);
            return;
        }
        IndexScreen.open();
    }

    public static void openToEntry(Identifier resourceLocation, int pageIndex){

        DocEntry entry = DocumentationRegistry.getEntry(resourceLocation);
        if(entry != null){
            PageHolderScreen pageHolderScreen = new PageHolderScreen(entry);
            pageHolderScreen.arrowIndex = pageIndex < entry.pages().size() ? pageIndex : 0;
            Minecraft.getInstance().setScreen(pageHolderScreen);
            return;
        }

        IndexScreen.open();
    }

    public static void drawStringScaled(GuiGraphicsExtractor graphics, Component component, int x, int y, int color, float scale, boolean shadow){
        var poseStack = graphics.pose();
        poseStack.pushMatrix();
        poseStack.translate(x + 3, y);
//        poseStack.scale(scale, scale);
        graphics.text(Minecraft.getInstance().font, component.copy().withStyle(component.getStyle().withFont(new net.minecraft.network.chat.FontDescription.Resource(Minecraft.UNIFORM_FONT))), 0, 0, color, shadow);
        poseStack.popMatrix();
    }

    public static void drawHeader(NuggetMultilLineLabel title, GuiGraphicsExtractor graphics, int x, int y){
        title.renderCenteredNoShadow(graphics, x, y + (title.getLineCount() > 1 ? 3 : 7), 8, 0);
    }

    public static void blit(GuiGraphicsExtractor graphics, DocAssets.BlitInfo info, int x, int y){
        graphics.blit(RenderPipelines.GUI_TEXTURED, info.location(), x, y, info.u(), info.v(), info.width(), info.height(), info.width(), info.height());
    }

    public static ItemStack renderIngredientAtAngle(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY, float angle, Ingredient ingredient) {
        if (ingredient.isEmpty()) {
            return ItemStack.EMPTY;
        }

        angle -= 90;
        int radius = 41;
        double xPos = x + nextXAngle(angle, radius);
        double yPos = y + nextYAngle(angle, radius);
        var ms = graphics.pose();
        ms.pushMatrix(); // This translation makes it not stuttery. It does not affect the tooltip as that is drawn separately later.
        ms.translate((float) (xPos - (int) xPos), (float) (yPos - (int) yPos));
        ItemStack hovered = DocClientUtils.renderIngredient(graphics, (int) xPos, (int) yPos, mouseX, mouseY, ingredient);
        ms.popMatrix();
        return hovered;
    }

    public static double nextXAngle(double angle, int radius) {
        return Math.cos(angle * Math.PI / 180D) * radius + 32;
    }

    public static double nextYAngle(double angle, int radius) {
        return Math.sin(angle * Math.PI / 180D) * radius + 32;
    }

    /**
     *
     * @return returns the hovered stack
     */
    public static ItemStack renderIngredient(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY, Ingredient ingr) {
        ItemStack[] stacks = GuiHelpers.ingredientStacks(ingr).toArray(ItemStack[]::new);
        if (stacks.length > 0) {
            return DocClientUtils.renderItemStack(graphics, x, y,mouseX, mouseY, stacks[(ClientInfo.ticksInGame / 20) % stacks.length]);
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack renderItemStack(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Font font = Minecraft.getInstance().font;
        graphics.item(stack, x, y);
        graphics.itemDecorations(font, stack, x, y);
        if(GuiUtils.isMouseInRelativeRange(mouseX, mouseY, x, y, 16, 16)){
            return stack;
        }
        return ItemStack.EMPTY;
    }

    public static void drawHeader(@Nullable Component title, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
        DocClientUtils.blit(guiGraphics, DocAssets.UNDERLINE, x, y + 9);
        if(title != null) {
            GuiHelpers.drawCenteredStringNoShadow(Minecraft.getInstance().font, guiGraphics, title, x + width / 2, y, 0);
        }
    }

    public static void drawHeaderNoUnderline(@Nullable Component title, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int mouseX, int mouseY, float partialTick){
        if(title != null) {
            GuiHelpers.drawCenteredStringNoShadow(Minecraft.getInstance().font, guiGraphics, title, x + width / 2, y, 0);
        }
    }

    public static void drawParagraph(Component text, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
        var poseStack = guiGraphics.pose();
        poseStack.pushMatrix();
        float scale = 1f;
        poseStack.translate(x + 1, y);
        //poseStack.scale(scale, scale);
        NuggetMultilLineLabel label = NuggetMultilLineLabel.create(Minecraft.getInstance().font, text.copy().withStyle(Style.EMPTY.withFont(new net.minecraft.network.chat.FontDescription.Resource(Minecraft.UNIFORM_FONT))), width );
        int lineHeight = 9;
        label.renderLeftAlignedNoShadow(guiGraphics, 0, 0, lineHeight, 0);

//        float dist = 0.124F;
//        for(int cycle = 0; cycle < 2; cycle++){
//            poseStack.translate(-dist, 0F);
//            label.renderLeftAlignedNoShadow(guiGraphics, 0, 0, lineHeight, 0);
//            poseStack.translate(dist, -dist);
//            label.renderLeftAlignedNoShadow(guiGraphics, 0, 0, lineHeight, 0);
//            poseStack.translate(dist, 0F);
//            label.renderLeftAlignedNoShadow(guiGraphics, 0, 0, lineHeight, 0);
//            poseStack.translate(-dist, dist);
//
//            dist = -dist;
//        }
        poseStack.popMatrix();
    }
}
