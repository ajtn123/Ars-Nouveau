package com.hollingsworth.arsnouveau.client.container;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.gui.buttons.GuiImageButton;
import com.hollingsworth.arsnouveau.setup.config.Config;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public class CraftingTerminalScreen extends AbstractStorageTerminalScreen<CraftingTerminalMenu> implements RecipeUpdateListener {
	private static final Identifier gui = ArsNouveau.prefix( "textures/gui/crafting_terminal.png");
	private static final Identifier gui_expanded = ArsNouveau.prefix( "textures/gui/crafting_terminal_expanded.png");
	private final TerminalRecipeBook recipeBookGui;
	private boolean widthTooNarrow;
	private static final Identifier RECIPE_BUTTON_TEXTURE = ArsNouveau.prefix( "textures/gui/recipe_book.png");
	private static final Identifier CLEAR_CRAFT_TEXTURE = ArsNouveau.prefix( "textures/gui/craft_clear.png");
	private static final Identifier EXPAND_TEXTURE = ArsNouveau.prefix( "textures/gui/expand_inventory.png");
	private static final Identifier COLLAPSE_TEXTURE = ArsNouveau.prefix( "textures/gui/collapse_inventory.png");

	public GuiImageButton btnClr;

	public GuiImageButton btnRecipeBook;
	public GuiImageButton btnExpand;
	public GuiImageButton btnCollapse;

	public CraftingTerminalScreen(CraftingTerminalMenu screenContainer, Inventory inv, Component titleIn) {
		super(screenContainer, inv, titleIn);

		recipeBookGui = new TerminalRecipeBook(screenContainer);
	}

	@Override
	public Identifier getGui() {
		return expanded ? gui_expanded : gui;
	}

	@Override
	protected void onUpdateSearch(String text) {
		if (IAutoFillTerminal.hasSync() || searchType == 1) {
			recipeBookGui.setSearchQuery(text);
		}
	}

	@Override
	protected void init() {
		rowCount = 3;
		super.init();
		this.widthTooNarrow = this.width < 379;
		this.recipeBookGui.init(this.width, this.height + 30, this.minecraft, this.widthTooNarrow);
		this.leftPos = this.recipeBookGui.updateScreenPosition(this.width, this.imageWidth);
		addWidget(recipeBookGui);
		this.setInitialFocus(this.recipeBookGui);
		int recipeButtonY = this.height / 2 - 34;
		int collapseButtonY = this.height / 2 + 23;
		btnClr = new GuiImageButton(leftPos + 86, recipeButtonY, 0,0,9,9,9,9, CLEAR_CRAFT_TEXTURE, b -> clearGrid());
		btnExpand = new GuiImageButton(leftPos + 86, recipeButtonY - 12, 0,0,14,3,14, 3, EXPAND_TEXTURE, b -> expandScreen());
		btnCollapse = new GuiImageButton(leftPos + 86, collapseButtonY, 0,0,14,3,14, 3, COLLAPSE_TEXTURE, b -> collapseScreen());
		btnCollapse.visible = this.expanded;
		btnExpand.visible = !this.expanded;
		addRenderableWidget(btnClr);
		addRenderableWidget(btnCollapse);
		addRenderableWidget(btnExpand);
		btnRecipeBook = addRenderableWidget(new GuiImageButton(leftPos + 98, recipeButtonY, 0, 0, 9, 9, 9, 9,
				RECIPE_BUTTON_TEXTURE, button -> toggleRecipeBook()));
		updateWidgetPositions();
		btnRecipeBook.visible = Config.SHOW_RECIPE_BOOK.get();
		onPacket();
	}

	private void toggleRecipeBook() {
		recipeBookGui.toggleVisibility();
		leftPos = recipeBookGui.updateScreenPosition(width, imageWidth);
		updateWidgetPositions();
		onUpdateSearch(searchField.getValue());
	}

	private void updateWidgetPositions() {
		searchField.setX(leftPos + 115);
		btnRecipeBook.setX(leftPos + 98);
		btnClr.setX(leftPos + 86);
		btnCollapse.setX(leftPos + 86);
		btnExpand.setX(leftPos + 86);
		buttonSortingType.setX(leftPos - 18);
		buttonDirection.setX(leftPos - 18);
		buttonSearchType.setX(leftPos - 18);
		for (var tab : tabButtons) {
			tab.setX(leftPos - 13);
		}
	}

	@Override
	protected void onExpandedChanged(boolean expanded) {
		super.onExpandedChanged(expanded);
		btnCollapse.visible = this.expanded;
		btnExpand.visible = !this.expanded;
		btnClr.visible = !this.expanded;
		btnRecipeBook.visible = !this.expanded && Config.SHOW_RECIPE_BOOK.get();
	}

	public void collapseScreen(){
		rowCount = 3;
		this.expanded = false;
		onExpandedChanged(false);
		syncSortSettings();
	}

	public void expandScreen(){
		rowCount = 7;
		this.expanded = true;
		if(this.recipeBookGui.isVisible()){
			toggleRecipeBook();
		}
		onExpandedChanged(true);
		syncSortSettings();
	}

	@Override
	public void containerTick() {
		super.containerTick();
		this.recipeBookGui.tick();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (recipeBookGui.isVisible() && widthTooNarrow) {
			extractBackground(graphics, mouseX, mouseY, partialTicks);
			hoveredSlot = null;
			slotIDUnderMouse = -1;
		} else {
			super.extractContents(graphics, mouseX, mouseY, partialTicks);
		}
		graphics.nextStratum();
		recipeBookGui.extractRenderState(graphics, mouseX, mouseY, partialTicks);
		NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Foreground(this, graphics, mouseX, mouseY, partialTicks));
		graphics.nextStratum();
		extractCarriedItem(graphics, mouseX, mouseY);
		extractSnapbackItem(graphics);
		if (!widthTooNarrow || !recipeBookGui.isVisible()) {
			extractTooltip(graphics, mouseX, mouseY);
		}
		recipeBookGui.extractTooltip(graphics, mouseX, mouseY, hoveredSlot);
	}

	@Override
	protected void extractSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractSlots(graphics, mouseX, mouseY);
		if (!expanded) recipeBookGui.extractGhostRecipe(graphics, true);
	}

	@Override
	protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
		return (!this.widthTooNarrow || !this.recipeBookGui.isVisible()) && super.isHovering(x, y, width, height, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.recipeBookGui.mouseClicked(event, doubleClick)) {
			this.setFocused(recipeBookGui);
			return true;
		} else {
			return this.widthTooNarrow && this.recipeBookGui.isVisible() || super.mouseClicked(event, doubleClick);
		}
	}

	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeftIn, int guiTopIn) {
		boolean flag = mouseX < guiLeftIn || mouseY < guiTopIn || mouseX >= guiLeftIn + this.imageWidth || mouseY >= guiTopIn + this.imageHeight;
		return this.recipeBookGui.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.imageHeight) && flag;
	}

	/**
	 * Called when the mouse is clicked over a slot or outside the gui.
	 */
	@Override
	protected void slotClicked(Slot slotIn, int slotId, int mouseButton, ContainerInput type) {
		super.slotClicked(slotIn, slotId, mouseButton, type);
		this.recipeBookGui.slotClicked(slotIn);
	}

	@Override
	public void recipesUpdated() {
		this.recipeBookGui.recipesUpdated();
	}

	@Override
	public void fillGhostRecipe(RecipeDisplay recipe) {
		this.recipeBookGui.fillGhostRecipe(recipe);
	}

	private void clearGrid() {
		this.minecraft.gameMode.handleInventoryButtonClick((this.menu).containerId, 0);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_S && hoveredSlot != null) {
			var ingredient = recipeBookGui.ghostItem(hoveredSlot);
			if (!ingredient.isEmpty()) {
				searchField.setValue(ingredient.getHoverName().getString());
				searchField.setFocused(false);
				return true;
			}
		}
		return recipeBookGui.keyPressed(event) || super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		return recipeBookGui.charTyped(event) || super.charTyped(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double x, double y) {
		return recipeBookGui.mouseDragged(event, x, y) || super.mouseDragged(event, x, y);
	}
}
