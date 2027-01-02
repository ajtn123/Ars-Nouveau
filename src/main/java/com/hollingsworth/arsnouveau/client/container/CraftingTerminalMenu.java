package com.hollingsworth.arsnouveau.client.container;

import com.hollingsworth.arsnouveau.api.recipe.RecipeIngredients;
import com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile;
import com.hollingsworth.arsnouveau.setup.registry.MenuRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CraftingTerminalMenu extends StorageTerminalMenu implements IAutoFillTerminal {
	public static class SlotCrafting extends Slot {
		public boolean active;

		public SlotCrafting(Container inventoryIn, int index, int xPosition, int yPosition) {
			super(inventoryIn, index, xPosition, yPosition);
			active = true;
		}

		@Override
		public boolean isActive() {
			return super.isActive() && active;
		}
	}

	public static class ActiveResultSlot extends ResultSlot{
		public boolean active;

		public ActiveResultSlot(Player pPlayer, CraftingContainer pCraftSlots, Container pContainer, int pSlot, int pXPosition, int pYPosition) {
			super(pPlayer, pCraftSlots, pContainer, pSlot, pXPosition, pYPosition);
			active = true;
		}

		@Override
		public boolean isActive() {
			return active;
		}
	}
	protected List<SlotCrafting> craftSlotList = new ArrayList<>();
	private final CraftingContainer craftMatrix;
	private final ResultContainer craftResult;
	private ActiveResultSlot craftingResultSlot;
	public CraftingTerminalMenu(int id, Inventory inv, CraftingLecternTile te) {
		super(MenuRegistry.STORAGE.get(), id, inv, te);
		craftMatrix = te.getCraftingInv(inv.player);
		craftResult = te.getCraftResult(inv.player);
		init();
		this.addPlayerSlots(inv, 13, 157);
		te.registerCrafting(this);
	}

	public CraftingTerminalMenu(int id, Inventory inv) {
		super(MenuRegistry.STORAGE.get(), id, inv);
		craftMatrix = new TransientCraftingContainer(this, 3, 3);
		craftResult = new ResultContainer();
		init();
		this.addPlayerSlots(inv, 13, 157);
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		if(te instanceof CraftingLecternTile craftingLecternTile) {
			craftingLecternTile.unregisterCrafting(this);
		}
	}

	private void init() {
		int x = -4;
		int y = 70;
		this.addSlot(craftingResultSlot = new ActiveResultSlot(pinv.player, craftMatrix, craftResult, 0, x + 130, y + 37) {
			@Override
			public void onTake(Player thePlayer, ItemStack stack) {
				if (thePlayer.level().isClientSide())
					return;
				this.checkTakeAchievements(stack);
				if (te instanceof CraftingLecternTile lectern) {
					lectern.craft(thePlayer, tabs.get(thePlayer.getUUID()));
				}
			}
		});
		if(craftMatrix != null) {
			for (int i = 0; i < 3; ++i) {
				for (int j = 0; j < 3; ++j) {
					SlotCrafting slot = new SlotCrafting(craftMatrix, j + i * 3, x + 36 + j * 18,  89 + i * 18);
					this.addSlot(slot);
					this.craftSlotList.add(slot);
				}
			}
		}
	}

	@Override
	public void addStorageSlots(boolean expanded) {
		super.addStorageSlots(expanded);
		if(craftSlotList != null){
			for(SlotCrafting slot : craftSlotList){
				slot.active = !expanded;
			}
			craftingResultSlot.active = !expanded;
		}
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slotIn) {
		return slotIn.container != craftResult && super.canTakeItemForPickAll(stack, slotIn);
	}

	@Override
	public ItemStack shiftClickItems(Player playerIn, int index) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();
			if (index == 0) {
				if(te == null)return ItemStack.EMPTY;
				((CraftingLecternTile) te).craftShift(playerIn, tabs.get(playerIn.getUUID()));
				if (!playerIn.level().isClientSide())
					broadcastChanges();
				return ItemStack.EMPTY;
			} else if (index > 0 && index < 10) {
				if(te == null)return ItemStack.EMPTY;
				ItemStack stack = te.pushStack(itemstack, tabs.get(playerIn.getUUID()));
				slot.set(stack);
				if (!playerIn.level().isClientSide())
					broadcastChanges();
			}
			slot.onTake(playerIn, itemstack1);
		}
		return ItemStack.EMPTY;
	}

	public void onCraftMatrixChanged() {
		broadcastChanges();
	}

	@Override
	public boolean clickMenuButton(Player playerIn, int id) {
		if(te != null && id == 0)
			((CraftingLecternTile) te).clear(playerIn, tabs.get(playerIn.getUUID()));
		else super.clickMenuButton(playerIn, id);
		return false;
	}

	@Override
	public void fillCraftSlotsStackedContents(StackedItemContents contents) {
		craftMatrix.fillStackedContents(contents);
		itemList.forEach(entry -> contents.accountSimpleStack(entry.getStack()
				.copyWithCount((int) Math.min(entry.getQuantity(), entry.getMaxStackSize()))));
	}

	@Override
	public PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear,
			RecipeHolder<?> holder, ServerLevel level, Inventory inventory) {
		if (!(te instanceof CraftingLecternTile lectern) || !(holder.value() instanceof CraftingRecipe recipe)
				|| recipe.getType() != RecipeType.CRAFTING || !craftingResultSlot.active) {
			return PostPlaceAction.NOTHING;
		}
		var placement = recipe.placementInfo();
		if (placement.isImpossibleToPlace()) return PostPlaceAction.PLACE_GHOST_RECIPE;
		ItemStack[][] inputs = new ItemStack[9][];
		PlaceRecipeHelper.placeRecipe(3, 3, recipe, placement.slotsToIngredientIndex(), (ingredient, slot, x, y) -> {
			if (slot < inputs.length && ingredient >= 0) {
				inputs[slot] = RecipeIngredients.itemHolders(placement.ingredients().get(ingredient))
						.map(item -> item.value().getDefaultInstance()).toArray(ItemStack[]::new);
			}
		});
		lectern.transferToGrid(inventory.player, inputs, tabs.get(inventory.player.getUUID()));
		return craftingResultSlot.hasItem() ? PostPlaceAction.NOTHING : PostPlaceAction.PLACE_GHOST_RECIPE;
	}

	@Override
	public void receive(ServerPlayer sender, HolderLookup.Provider reg, CompoundTag message) {
		if (sender.isSpectator() || !(te instanceof CraftingLecternTile lectern)) {
			return;
		}
		super.receive(sender, reg, message);
		if(message.contains("i")) {
			ItemStack[][] stacks = new ItemStack[9][];
			ListTag list = message.getListOrEmpty("i");
			var ops = reg.createSerializationContext(NbtOps.INSTANCE);
			for (int i = 0;i < list.size();i++) {
				CompoundTag nbttagcompound = list.getCompoundOrEmpty(i);
				int slot = nbttagcompound.getByteOr("s", (byte) -1);
				int size = nbttagcompound.getByteOr("l", (byte) 0);
				if (slot < 0 || slot >= stacks.length || size < 0) {
					continue;
				}
				stacks[slot] = new ItemStack[size];
				for (int j = 0; j < size; j++) {
					stacks[slot][j] = nbttagcompound.read("i" + j, ItemStack.CODEC, ops).orElse(ItemStack.EMPTY);
				}
			}
			lectern.transferToGrid(sender, stacks, tabs.get(sender.getUUID()));
		}
	}

	@Override
	public List<StoredItemStack> getStoredItems() {
		return itemList;
	}
}
