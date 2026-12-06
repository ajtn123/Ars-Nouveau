package com.hollingsworth.arsnouveau.common.block.tile;

import com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu;
import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import java.util.*;
import java.util.function.Function;

public class CraftingLecternTile extends StorageLecternTile implements GeoBlockEntity {
	private Function<UUID, AbstractContainerMenu> craftingContainer = (uuid) -> new AbstractContainerMenu(MenuType.CRAFTING, 0) {
		@Override
		public boolean stillValid(Player player) {
			return false;
		}

		@Override
		public void slotsChanged(Container inventory) {
			if (level != null && !level.isClientSide() && uuid != null) {
				onCraftingMatrixChanged(uuid);
			}
		}

		@Override
		public ItemStack quickMoveStack(Player p_38941_, int p_38942_) {
			return ItemStack.EMPTY;
		}
	};
	private final RecipeManager.CachedCheck<CraftingInput, CraftingRecipe> craftingCheck = RecipeManager.createCheck(RecipeType.CRAFTING);
	private final TransientCustomContainer legacyCraftMatrix = new TransientCustomContainer(craftingContainer.apply(null), 3, 3);
	public final Map<UUID, TransientCustomContainer> craftingMatrices = new HashMap<>();
	private final Map<UUID, ResultContainer> craftingResults = new HashMap<>();
	private HashSet<CraftingTerminalMenu> craftingListeners = new HashSet<>();


	public CraftingLecternTile(BlockPos pos, BlockState state) {
		super(BlockRegistry.CRAFTING_LECTERN_TILE.get(), pos, state);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level instanceof ServerLevel world) {
			Containers.dropContents(world, pos, legacyCraftMatrix);
			for (TransientCustomContainer matrix : craftingMatrices.values()) {
				Containers.dropContents(world, pos, matrix);
			}
			world.updateNeighbourForOutputSignal(pos, state.getBlock());
		}
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory plInv, Player arg2) {
		onCraftingMatrixChanged(arg2.getUUID());
		return new CraftingTerminalMenu(id, plInv, this);
	}

	private void saveCraftMatrix(ValueOutput output, TransientCustomContainer craftingMatrix) {
		var slots = output.childrenList("CraftingTable");
		for (int i = 0; i < craftingMatrix.getContainerSize(); ++i) {
			ItemStack itemstack = craftingMatrix.getItem(i);
			if (!itemstack.isEmpty()) {
				ValueOutput slot = slots.addChild();
				slot.putInt("Slot", i);
				slot.store("item", ItemStack.CODEC, itemstack);
			}
		}
	}

	@Override
	public void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);

		if (legacyCraftMatrix != null && !legacyCraftMatrix.isEmpty()) {
			saveCraftMatrix(output, legacyCraftMatrix);
		}

		var matrices = output.childrenList("CraftingMatrices");
		for (Map.Entry<UUID, TransientCustomContainer> entry : craftingMatrices.entrySet()) {
			ValueOutput matrix = matrices.addChild();
			matrix.store("UUID", UUIDUtil.CODEC, entry.getKey());
			saveCraftMatrix(matrix, entry.getValue());
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		for (ValueInput matrix : input.childrenListOrEmpty("CraftingMatrices")) {
			matrix.read("UUID", UUIDUtil.CODEC).ifPresent(uuid -> loadCraftMatrix(matrix, getCraftingInv(uuid)));
		}
		loadCraftMatrix(input, legacyCraftMatrix);
	}

	private void loadCraftMatrix(ValueInput input, TransientCustomContainer matrix) {
		for (int index = 0; index < matrix.getContainerSize(); index++) {
			matrix.setItemNoUpdate(index, ItemStack.EMPTY);
		}
		for (ValueInput entry : input.childrenListOrEmpty("CraftingTable")) {
			int index = entry.getIntOr("Slot", -1);
			if (index >= 0 && index < matrix.getContainerSize()) {
				matrix.setItemNoUpdate(index, entry.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY));
			}
		}
	}

	public TransientCustomContainer getCraftingInv(Player player) {
		return getCraftingInv(player.getUUID());
	}

	public NonNullList<ItemStack> getInitialInventory(int width, int height) {
		NonNullList<ItemStack> inventory = NonNullList.withSize(width * height, ItemStack.EMPTY);

		if (!legacyCraftMatrix.isEmpty()) {
			for(int i = 0; i < legacyCraftMatrix.getContainerSize(); ++i) {
				ItemStack itemstack = legacyCraftMatrix.getItem(i);
				inventory.set(i, itemstack);
				legacyCraftMatrix.setItem(i, ItemStack.EMPTY);
			}
		}

		return inventory;
	}

	public TransientCustomContainer getCraftingInv(UUID uuid) {
		return craftingMatrices.computeIfAbsent(uuid,
				(key) -> new TransientCustomContainer(craftingContainer.apply(uuid), 3, 3, getInitialInventory(3, 3)));
	}

	public ResultContainer getCraftResult(Player player) {
		return getCraftResult(player.getUUID());
	}

	public ResultContainer getCraftResult(UUID uuid) {
		return craftingResults.computeIfAbsent(uuid, (key) -> new ResultContainer());
	}

	public void craftShift(Player player, @Nullable String tab) {
		ResultContainer craftResult = getCraftResult(player);
		TransientCustomContainer craftMatrix = getCraftingInv(player);

		List<ItemStack> craftedItemsList = new ArrayList<>();
		int amountCrafted = 0;
		ItemStack crafted = craftResult.getItem(0);
		if (crafted.isEmpty()) {
			return;
		}
		do {
			craft(player, tab);
			craftedItemsList.add(crafted.copy());
			amountCrafted += crafted.getCount();
		} while (ItemStack.matches(crafted, craftResult.getItem(0)) && amountCrafted + crafted.getCount() <= crafted.getMaxStackSize());

		for (ItemStack craftedItem : craftedItemsList) {
			player.getInventory().add(craftedItem);
			if (!craftedItem.isEmpty()) {
				ItemStack is = pushStack(craftedItem, tab);
				if(!is.isEmpty()) {
					Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), is);
				}
			}
		}

		crafted.onCraftedBy(player, amountCrafted);
		var copyStack = crafted.copy();
		copyStack.setCount(amountCrafted);
		EventHooks.firePlayerCraftingEvent(player, copyStack, craftMatrix);
	}

	public void craft(Player thePlayer, @Nullable String tab) {
		if (!(level instanceof ServerLevel world)) {
			return;
		}
		TransientCustomContainer craftMatrix = getCraftingInv(thePlayer);

		var positioned = craftMatrix.asPositionedCraftInput();
		var input = positioned.input();
		var recipe = craftingCheck.getRecipeFor(input, world).orElse(null);
		if (recipe == null) {
			return;
		}
		boolean playerInvUpdate = false;
		List<ItemStack> remainingItems = recipe.value().getRemainingItems(input);
		for (int i = 0; i < 9; ++i) {
			ItemStack currentStack = craftMatrix.getItem(i);
			ItemStack oldItem = currentStack.copy();
			int column = i % craftMatrix.getWidth() - positioned.left();
			int row = i / craftMatrix.getWidth() - positioned.top();
			int remainderIndex = row * input.width() + column;
			ItemStack rem = column >= 0 && column < input.width() && row >= 0 && row < input.height()
					&& remainderIndex < remainingItems.size() ? remainingItems.get(remainderIndex) : ItemStack.EMPTY;
			if (!currentStack.isEmpty()) {
				craftMatrix.removeItemNoUpdate(i, 1);
				currentStack = craftMatrix.getItem(i);
			}
			if(currentStack.isEmpty() && !oldItem.isEmpty()) {
				StoredItemStack is = pullStack(new StoredItemStack(oldItem), 1, tab);
				if(is == null) {
					for(int j = 0;j<thePlayer.getInventory().getContainerSize();j++) {
						ItemStack st = thePlayer.getInventory().getItem(j);
						if (ItemStack.isSameItemSameComponents(oldItem, st)) {
							st = thePlayer.getInventory().removeItem(j, 1);
							if(!st.isEmpty()) {
								is = new StoredItemStack(st, 1);
								playerInvUpdate = true;
								break;
							}
						}
					}
				}
				if(is != null) {
					craftMatrix.setItemNoUpdate(i, is.getActualStack());
					currentStack = craftMatrix.getItem(i);
				}
			}
			if (rem.isEmpty()) {
				continue;
			}
			if (currentStack.isEmpty()) {
				craftMatrix.setItemNoUpdate(i, rem);
				continue;
			}
			if (ItemStack.isSameItemSameComponents(currentStack, rem)
					&& currentStack.getCount() + rem.getCount() <= currentStack.getMaxStackSize()) {
				rem.grow(currentStack.getCount());
				craftMatrix.setItemNoUpdate(i, rem);
				continue;
			}
			rem = pushStack(rem, tab);
			if(rem.isEmpty() || thePlayer.getInventory().add(rem)){
				continue;
			}
			thePlayer.drop(rem, false);
		}
		if(playerInvUpdate) {
			thePlayer.containerMenu.broadcastChanges();
		}
		onCraftingMatrixChanged(thePlayer.getUUID());
	}

	public void unregisterCrafting(CraftingTerminalMenu containerCraftingTerminal) {
		craftingListeners.remove(containerCraftingTerminal);
	}

	public void registerCrafting(CraftingTerminalMenu containerCraftingTerminal) {
		craftingListeners.add(containerCraftingTerminal);
	}

	protected void onCraftingMatrixChanged(UUID uuid) {
		if (!(level instanceof ServerLevel world)) {
			return;
		}
		ResultContainer craftResult = getCraftResult(uuid);
		TransientCustomContainer craftMatrix = getCraftingInv(uuid);
		CraftingInput input = craftMatrix.asCraftInput();
		craftResult.setItem(0, craftingCheck.getRecipeFor(input, world).map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY));

		craftingListeners.forEach(CraftingTerminalMenu::onCraftMatrixChanged);
		setChanged();
	}

	public void clear(Player player, @Nullable String tab) {
		TransientCustomContainer craftMatrix = getCraftingInv(player);

		for (int i = 0; i < craftMatrix.getContainerSize(); i++) {
			ItemStack st = craftMatrix.removeItemNoUpdate(i);
			if(!st.isEmpty()) {
				pushOrDrop(st, tab);
			}
		}
		onCraftingMatrixChanged(player.getUUID());
	}

	public void transferToGrid(Player player, ItemStack[][] ingredients, @Nullable String tab) {
		clear(player, tab);
		TransientCustomContainer craftMatrix = getCraftingInv(player);
		for (int i = 0; i < 9; i++) {
			ItemStack[] ingredient = ingredients[i];
			if (ingredient == null) {
				continue;
			}
			Map<Item, Long> inv = itemCounts;
			// sort ingredient by the amount of items in the inv map
			ingredient = Arrays.stream(ingredient).filter(Objects::nonNull).sorted(Comparator.comparingLong(a -> inv.getOrDefault(((ItemStack)a).getItem(), 0L)).reversed()).toArray(ItemStack[]::new);

			// Sort ingredient by the amount of items in this inventory
			ItemStack stack = ItemStack.EMPTY;
			for (ItemStack itemStack : ingredient) {
				ItemStack pulled = pullStack(itemStack, tab);
				if (!pulled.isEmpty()) {
					stack = pulled;
					break;
				}
			}
			if (stack.isEmpty()) {
				for (ItemStack itemStack : ingredient) {
					boolean br = false;
					Inventory playerInv = player.getInventory();
					for (int k = 0; k < playerInv.getContainerSize(); k++) {
						if (ItemStack.isSameItem(playerInv.getItem(k), itemStack)) {
							stack = playerInv.removeItem(k, 1);
							br = true;
							break;
						}
					}
					if (br)
						break;
				}
			}
			if (!stack.isEmpty()) {
				craftMatrix.setItem(i, stack);
			}
		}
		onCraftingMatrixChanged(player.getUUID());
	}

	private ItemStack pullStack(ItemStack itemStack, @Nullable String tab) {
		StoredItemStack is = pullStack(new StoredItemStack(itemStack), 1, tab);
		if(is == null)return ItemStack.EMPTY;
		else return is.getActualStack();
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>("controller", 1, (event -> {
			event.controller().setAnimation(RawAnimation.begin().thenPlay("ledger_float"));
			return PlayState.CONTINUE;
		})));
	}
	AnimatableInstanceCache AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this);
	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return AnimatableInstanceCache;
	}
}
