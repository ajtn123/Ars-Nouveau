package com.hollingsworth.arsnouveau.common.block.tile;

import com.google.common.collect.EvictingQueue;
import com.google.common.math.LongMath;
import com.hollingsworth.arsnouveau.api.client.ITooltipProvider;
import com.hollingsworth.arsnouveau.api.item.IWandable;
import com.hollingsworth.arsnouveau.api.item.inv.*;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.api.util.InvUtil;
import com.hollingsworth.arsnouveau.client.container.SortSettings;
import com.hollingsworth.arsnouveau.client.container.StorageTerminalMenu;
import com.hollingsworth.arsnouveau.client.container.StoredItemStack;
import com.hollingsworth.arsnouveau.client.particle.ColorPos;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.common.block.ITickable;
import com.hollingsworth.arsnouveau.common.datagen.BlockTagProvider;
import com.hollingsworth.arsnouveau.common.entity.EntityBookwyrm;
import com.hollingsworth.arsnouveau.common.entity.goal.bookwyrm.TransferTask;
import com.hollingsworth.arsnouveau.common.items.ItemScroll;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.config.Config;
import com.hollingsworth.arsnouveau.setup.config.ServerConfig;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.*;


public class StorageLecternTile extends ModdedTile implements MenuProvider, ITickable, IWandable, ITooltipProvider {
    public Map<String, InventoryManager> tabManagerMap = new HashMap<>();
    public Map<String, Map<StoredItemStack, Long>> itemsByTab = new HashMap<>();
    public Map<Item, Long> itemCounts = new HashMap<>();
    public Map<UUID, String> searches = new HashMap<>();
    public boolean updateItems;
    public List<BlockPos> connectedInventories = new ArrayList<>();
    private final Map<BlockPos, Direction> connectedSides = new HashMap<>();
    public List<String> tabNames = new ArrayList<>();
    public List<HandlerPos> handlerPosList = new ArrayList<>();

    public SortSettings sortSettings = new SortSettings();
    public BlockPos mainLecternPos;
    public List<UUID> bookwyrmUUIDs = new ArrayList<>();
    public int backoffTicks;
    public int checkPlayerRangeTicks;
    public boolean canCreateTasks = false;
    public static final String TAB_ALL = "8f6fe318-4ca6-4b29-ab63-15ec5289f5c9";

    public Queue<TransferTask> transferTasks = EvictingQueue.create(10);
    private final ResourceHandler<ItemResource> itemNetwork = new DelegatingResourceHandler<>(this::resolveItemNetwork) {
        @Override
        protected int convertIndex(int index) {
            return index;
        }
    };
    private final List<TransferTask> pendingInsertions = new ArrayList<>();
    private final SnapshotJournal<Integer> insertionJournal = new SnapshotJournal<>() {
        @Override
        protected Integer createSnapshot() {
            return pendingInsertions.size();
        }

        @Override
        protected void revertToSnapshot(Integer size) {
            pendingInsertions.subList(size, pendingInsertions.size()).clear();
        }

        @Override
        protected void onRootCommit(Integer originalSize) {
            updateItems = true;
            pendingInsertions.forEach(StorageLecternTile.this::addTransferTask);
            pendingInsertions.clear();
        }
    };


    public StorageLecternTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.CRAFTING_LECTERN_TILE.get(), pos, state);
    }

    public StorageLecternTile(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
    }

    public InventoryManager getInvManager(@Nullable String tab) {
        if (level instanceof ServerLevel && (updateItems || !tabManagerMap.containsKey(TAB_ALL))) {
            updateItems();
            updateItems = false;
        }
        if (tab == null || tab.isEmpty())
            return tabManagerMap.getOrDefault(TAB_ALL, new InventoryManager());
        return tabManagerMap.getOrDefault(tab, tabManagerMap.getOrDefault(TAB_ALL, new InventoryManager()));
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory plInv, Player arg2) {
        return new StorageTerminalMenu(id, plInv, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("ars_nouveau.storage_lectern");
    }

    public Map<StoredItemStack, Long> getStacks(@Nullable String tabName) {
        updateItems = true;
        if (tabName == null || tabName.isEmpty()) {
            return itemsByTab.getOrDefault(TAB_ALL, new HashMap<>());
        }
        return itemsByTab.getOrDefault(tabName, itemsByTab.getOrDefault(TAB_ALL, new HashMap<>()));
    }

    public List<String> getTabNames() {
        tabNames = new ArrayList<>();
        for (BlockPos pos : connectedInventories) {
            BlockEntity tile = level.getBlockEntity(pos);
            if (tile instanceof Nameable provider && provider.hasCustomName()) {
                String tabName = provider.getCustomName().getString().trim();
                if (!tabName.isEmpty()) {
                    tabNames.add(provider.getDisplayName().getString());
                }
            }
        }
        return tabNames;
    }

    public StoredItemStack pullStack(StoredItemStack stack, int max, @Nullable String tabName) {
        if (stack == null || max <= 0) {
            return null;
        }
        ItemStack st = stack.getStack();
        MultiExtractedReference pulled = getInvManager(tabName).extractItemFromAll(st, max, true);
        if (pulled.getExtracted().isEmpty()) {
            return null;
        }
        addExtractTasks(pulled);
        return new StoredItemStack(pulled.getExtracted());
    }

    private void addExtractTasks(MultiExtractedReference multiSlotReference) {
        if (multiSlotReference.getExtracted().isEmpty() || !canCreateTasks) {
            return;
        }

        for (ExtractedStack extractedStack : multiSlotReference.getSlots()) {
            BlockPos pos = handlerPosList.stream().filter(handlerPos -> handlerPos.handler().equals(extractedStack.getHandler())).findFirst().map(HandlerPos::pos).orElse(null);
            if (pos != null) {
                addTransferTask(new TransferTask(pos.above(), getBlockPos().above(), extractedStack.stack, level.getGameTime()));
            }
        }
    }

    private void addInsertTasks(ItemStack stack, MultiInsertReference reference) {
        if (reference.isEmpty() || stack.isEmpty() || !canCreateTasks) {
            return;
        }
        for (SlotReference extractedStack : reference.getSlots()) {
            BlockPos pos = handlerPosList.stream().filter(handlerPos -> handlerPos.handler().equals(extractedStack.getHandler())).findFirst().map(HandlerPos::pos).orElse(null);
            if (pos != null) {
                addTransferTask(new TransferTask(getBlockPos().above(), pos.above(), stack, level.getGameTime()));
            }
        }
    }

    public void addTransferTask(TransferTask task) {
        if (!canCreateTasks) {
            return;
        }
        transferTasks.add(task);
    }


    public @Nullable TransferTask getTransferTask() {
        TransferTask task;
        while ((task = transferTasks.poll()) != null) {
            if (level.getGameTime() - task.gameTime <= 200) {
                return task;
            }
        }
        return null;
    }


    public StoredItemStack pushStack(StoredItemStack stack, @Nullable String tab) {
        if (stack == null) {
            return null;
        }
        ItemStack copyStack = stack.getActualStack().copy();
        MultiInsertReference reference = getInvManager(tab).insertStackWithReference(stack.getActualStack());
        ItemStack remaining = reference.getRemainder();
        if (!reference.isEmpty()) {
            addInsertTasks(copyStack, reference);
        }
        if (remaining.isEmpty()) {
            return null;
        }
        return new StoredItemStack(remaining);
    }

    public ItemStack pushStack(ItemStack itemstack, @Nullable String tab) {
        StorageLecternTile mainLectern = getMainLectern();
        if (mainLectern == null) {
            return itemstack;
        }
        StoredItemStack is = mainLectern.pushStack(new StoredItemStack(itemstack), tab);
        return is == null ? ItemStack.EMPTY : is.getActualStack();
    }

    public void pushOrDrop(ItemStack st, @Nullable String tabName) {
        if (st.isEmpty()) return;
        StoredItemStack st0 = pushStack(new StoredItemStack(st), tabName);
        if (st0 != null) {
            Containers.dropItemStack(level, worldPosition.getX() + .5f, worldPosition.getY() + .5f, worldPosition.getZ() + .5f, st0.getActualStack());
        }
    }

    @Override
    public void onWanded(Player playerEntity) {
        mainLecternPos = null;
        updateBlock();
    }

    @Override
    public void onFinishedConnectionLast(@Nullable BlockPos storedPos, @Nullable Direction side, @Nullable LivingEntity storedEntity, Player playerEntity) {
        if (storedPos == null || level == null) {
            return;
        }
        BlockEntity tile = level.getBlockEntity(storedPos);
        if(tile instanceof StorageLecternTile newMasterLectern){
            return;
        }

        var handler = level.getCapability(Capabilities.Item.BLOCK, storedPos, side);
        if (handler == null) {
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.no_tile"));
            return;
        }
        if (BlockUtil.distanceFrom(storedPos, worldPosition) > ServerConfig.LECTERN_LINK_RANGE.get()) {
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.inv_too_far", ServerConfig.LECTERN_LINK_RANGE.get()));
            return;
        }
        if(this.getBlockPos().equals(storedPos)){
            return;
        }

        if (this.connectedInventories.contains(storedPos)) {
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.removed"));
            this.connectedInventories.remove(storedPos);
            this.connectedSides.remove(storedPos);
        } else {
            if (this.connectedInventories.size() >= this.getMaxConnectedInventories()) {
                PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.too_many"));
                return;
            }
            BlockPos inventoryPos = storedPos.immutable();
            this.connectedInventories.add(inventoryPos);
            if (side != null) {
                this.connectedSides.put(inventoryPos, side);
            }
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.from_set"));
        }
        this.mainLecternPos = null;
        updateBlock();
        updateItems = true;
    }

    @Override
    public void onFinishedConnectionFirst(@Nullable BlockPos storedPos, @Nullable Direction side, @Nullable LivingEntity storedEntity, Player playerEntity) {
        if (storedPos == null || storedPos.equals(worldPosition) || level == null) {
            return;
        }
        BlockEntity tile = level.getBlockEntity(storedPos);
        if (!(tile instanceof StorageLecternTile)) {
            return;
        }
        if (BlockUtil.distanceFrom(storedPos, worldPosition) > ServerConfig.LECTERN_LINK_RANGE.get()) {
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.lectern_too_far", ServerConfig.LECTERN_LINK_RANGE.get()));
            return;
        }
        this.mainLecternPos = storedPos.immutable();
        this.connectedInventories.clear();
        this.connectedSides.clear();
        updateItems = true;
        PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.lectern_chained", storedPos.getX(), storedPos.getY(), storedPos.getZ()));
        updateBlock();
    }

    @Override
    public List<ColorPos> getWandHighlight(List<ColorPos> list) {
        if (mainLecternPos != null) {
            list.add(ColorPos.centered(mainLecternPos, ParticleColor.TO_HIGHLIGHT));
            return list;
        }
        for (BlockPos pos : connectedInventories) {
            list.add(ColorPos.centered(pos, ParticleColor.FROM_HIGHLIGHT));
        }
        for (EntityBookwyrm bookwyrm : getBookwyrmEntities()) {
            list.add(ColorPos.centered(bookwyrm.blockPosition(), ParticleColor.GREEN));
        }
        return list;
    }

	@Override
	public void tick() {
		if(level.isClientSide())
			return;
		if(backoffTicks > 0){
			backoffTicks--;
		}
		if(backoffTicks <= 0 && level.getGameTime() % 20 == 0){
			insertNearbyItems();
		}
		if(checkPlayerRangeTicks > 0){
			checkPlayerRangeTicks--;
		}
		if(checkPlayerRangeTicks <= 0){
			// Turn off bookwyrm tasks if no player is nearby
			checkPlayerRangeTicks = 60 + level.getRandom().nextInt(5);
			canCreateTasks = false;
			ServerLevel serverLevel = (ServerLevel) level;
			for(ServerPlayer serverPlayer : serverLevel.players()){
				if(BlockUtil.distanceFrom(serverPlayer.position(), this.getBlockPos()) < 40){
					canCreateTasks = true;
					break;
				}
			}
		}
		if(updateItems) {
			updateItems();
			updateItems = false;
		}
	}

    public void updateItems() {
        itemsByTab.clear();
        tabManagerMap.clear();
        this.handlerPosList = new ArrayList<>();
        Map<String, List<FilterableItemHandler>> mappedFilterables = new HashMap<>();
        itemsByTab.put(TAB_ALL, new HashMap<>());
        mappedFilterables.put(TAB_ALL, new ArrayList<>());
        for (BlockPos pos : connectedInventories) {
            var resourceHandler = resolveInventory(pos);
            if (resourceHandler == null) {
                continue;
            }
            BlockEntity invTile = level.getBlockEntity(pos);
            IItemHandler handler = IItemHandler.of(resourceHandler);
            StorageItemHandler storageItemHandler = new StorageItemHandler(handler, InvUtil.filtersOnBlock(level, pos, resourceHandler));
            mappedFilterables.computeIfAbsent(TAB_ALL, s -> new ArrayList<>()).add(storageItemHandler);
            handlerPosList.add(new HandlerPos(pos, handler));
            String tabName = invTile instanceof Nameable nameable && nameable.hasCustomName()
                    ? nameable.getCustomName().getString() : TAB_ALL;
            if (!TAB_ALL.equals(tabName)) {
                mappedFilterables.computeIfAbsent(tabName, s -> new ArrayList<>()).add(storageItemHandler);
            }
            Map<StoredItemStack, Long> namedTab = itemsByTab.computeIfAbsent(tabName, key -> new HashMap<>());
            Map<StoredItemStack, Long> allItems = itemsByTab.get(TAB_ALL);
            for (int slot = 0; slot < resourceHandler.size(); slot++) {
                ItemResource resource = resourceHandler.getResource(slot);
                long amount = resourceHandler.getAmountAsLong(slot);
                if (!resource.isEmpty() && amount > 0) {
                    StoredItemStack stack = new StoredItemStack(resource.toStack(), amount);
                    allItems.merge(stack, amount, LongMath::saturatedAdd);
                    if (namedTab != allItems) {
                        namedTab.merge(stack, amount, LongMath::saturatedAdd);
                    }
                }
            }
        }
        mappedFilterables.forEach((tab, filterables) -> tabManagerMap.put(tab, new InventoryManager(filterables)));
        itemCounts = new HashMap<>();
        itemsByTab.get(TAB_ALL).forEach((stack, amount) ->
                itemCounts.merge(stack.getStack().getItem(), amount, LongMath::saturatedAdd));
    }

    public List<EntityBookwyrm> getBookwyrmEntities() {
        List<EntityBookwyrm> bookwyrmEntities = new ArrayList<>();
        for (UUID uuid : bookwyrmUUIDs) {
            if (level instanceof ServerLevel serverLevel) {
                Entity entity = serverLevel.getEntity(uuid);
                if (entity instanceof EntityBookwyrm bookwyrm) {
                    bookwyrmEntities.add(bookwyrm);
                }
            }
        }
        return bookwyrmEntities;
    }

	public void insertNearbyItems(){
		// Get adjacent inventories
		StorageLecternTile mainLectern = getMainLectern();
		if(mainLectern == null)
			return;
		for(Direction dir : Direction.values()){
			BlockPos pos = this.worldPosition.relative(dir);
			if(level.getBlockState(pos).is(BlockTagProvider.AUTOPULL_DISABLED)){
				continue;
			}
			if (level.getBlockEntity(pos) instanceof StorageLecternTile || mainLectern.connectedInventories.contains(pos))
				continue;
			var handler = level.getCapability(Capabilities.Item.BLOCK, pos, dir.getOpposite());
			if(handler == null)
				continue;
			for (int slot = 0; slot < handler.size(); slot++) {
				ItemResource resource = handler.getResource(slot);
				if (resource.isEmpty())
					continue;
				var source = RangedResourceHandler.ofSingleIndex(handler, slot);
				if (ResourceHandlerUtil.moveFirst(source, mainLectern.itemNetwork, resource::equals, resource.getMaxStackSize(), null) != null) {
					return;
				}
			}
		}
		backoffTicks = 100 + level.getRandom().nextInt(20);
	}

    public void removeBookwyrm(EntityBookwyrm bookwyrm) {
        bookwyrmUUIDs.remove(bookwyrm.getUUID());
        updateBlock();
    }

    public boolean canInteractWith(Player player) {
        return !this.isRemoved();
    }

    public boolean openMenu(Player player) {
        StorageLecternTile mainLectern = getMainLectern();
        if (mainLectern == null)
            return false;
        player.openMenu(mainLectern);
        return true;
    }

    public @Nullable StorageLecternTile getMainLectern() {
        return getMainLectern(new ArrayList<>());
    }

    public @Nullable StorageLecternTile getMainLectern(List<BlockPos> visitedPos) {
        if (level == null || isRemoved()) {
            return null;
        }
        if (mainLecternPos == null)
            return this;
        if (visitedPos.contains(mainLecternPos))
            return null;
        visitedPos.add(mainLecternPos);
        if (level.isLoaded(mainLecternPos) &&
            level.getBlockEntity(mainLecternPos) instanceof StorageLecternTile storageTerminalBlockEntity) {
            return storageTerminalBlockEntity.getMainLectern(visitedPos);
        }
        return null;
    }

    public void setSorting(SortSettings sortSettings) {
        this.sortSettings = sortSettings;
        updateBlock();
    }

    public int getMaxConnectedInventories() {
        return getBookwyrmEntities().size() * Config.BOOKWYRM_LIMIT.get();
    }

    public @Nullable EntityBookwyrm addBookwyrm() {
        if (level.isClientSide())
            return null;
        EntityBookwyrm bookwyrm = new EntityBookwyrm(level, this.getBlockPos());
        bookwyrm.setPos(this.getBlockPos().getX() + 0.5, this.getBlockPos().getY() + 1, this.getBlockPos().getZ() + 0.5);
        level.addFreshEntity(bookwyrm);
        bookwyrmUUIDs.add(bookwyrm.getUUID());
        updateBlock();
        return bookwyrm;
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("settings", SortSettings.CODEC, sortSettings);
        var inventories = output.childrenList("invs");
        for (BlockPos pos : connectedInventories) {
            ValueOutput inventory = inventories.addChild();
            inventory.putInt("x", pos.getX());
            inventory.putInt("y", pos.getY());
            inventory.putInt("z", pos.getZ());
            inventory.storeNullable("side", Direction.CODEC, connectedSides.get(pos));
        }
        if (mainLecternPos != null) {
            output.putLong("mainLecternPos", mainLecternPos.asLong());
        }
        var bookwyrms = output.list("bookwyrmUUIDs", UUIDUtil.CODEC);
        bookwyrmUUIDs.forEach(bookwyrms::add);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        sortSettings = input.read("settings", SortSettings.CODEC).orElseGet(SortSettings::new);
        connectedInventories.clear();
        connectedSides.clear();
        for (ValueInput inventory : input.childrenListOrEmpty("invs")) {
            BlockPos pos = new BlockPos(inventory.getIntOr("x", 0), inventory.getIntOr("y", 0), inventory.getIntOr("z", 0));
            connectedInventories.add(pos);
            inventory.read("side", Direction.CODEC).ifPresent(side -> connectedSides.put(pos, side));
        }
        mainLecternPos = input.getLong("mainLecternPos").map(BlockPos::of).orElse(null);
        bookwyrmUUIDs = new ArrayList<>(input.listOrEmpty("bookwyrmUUIDs", UUIDUtil.CODEC).stream().toList());
        updateItems = true;
    }

    public String getLastSearch(Player player) {
        return searches.getOrDefault(player.getUUID(), "");
    }

    public void setLastSearch(Player sender, String string) {
        searches.put(sender.getUUID(), string);
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        if (mainLecternPos != null) {
            tooltip.add(Component.translatable("ars_nouveau.storage.lectern_chained", mainLecternPos.getX(), mainLecternPos.getY(), mainLecternPos.getZ()));
        } else {
            tooltip.add(Component.translatable("ars_nouveau.storage.num_connected", connectedInventories.size()));
            tooltip.add(Component.translatable("ars_nouveau.storage.num_bookwyrms", bookwyrmUUIDs.size()));
        }
    }

    public ResourceHandler<ItemResource> getItemNetwork() {
        return itemNetwork;
    }

    private ResourceHandler<ItemResource> resolveItemNetwork() {
        StorageLecternTile main = getMainLectern();
        if (main == null) {
            return EmptyResourceHandler.instance();
        }
        List<LecternInvWrapper.LinkedInventory> inventories = new ArrayList<>();
        for (BlockPos pos : main.connectedInventories) {
            var handler = main.resolveInventory(pos);
            if (handler != null) {
                inventories.add(new LecternInvWrapper.LinkedInventory(pos, handler, stack -> {
                    var filters = InvUtil.filtersOnBlock(main.level, pos, handler);
                    var preference = FilterableItemHandler.getHighestPreference(stack, filters);
                    return preference == ItemScroll.SortPref.INVALID ? LecternInvWrapper.DENIED : preference.ordinal();
                }));
            }
        }
        return new LecternInvWrapper(inventories, main::recordInsertion);
    }

    private @Nullable ResourceHandler<ItemResource> resolveInventory(BlockPos pos) {
        if (!level.hasChunkAt(pos) || level.getBlockEntity(pos) instanceof StorageLecternTile) {
            return null;
        }
        return level.getCapability(Capabilities.Item.BLOCK, pos, connectedSides.get(pos));
    }

    private void recordInsertion(BlockPos pos, ItemStack stack, TransactionContext transaction) {
        insertionJournal.updateSnapshots(transaction);
        if (canCreateTasks) {
            pendingInsertions.add(new TransferTask(getBlockPos().above(), pos.above(), stack, level.getGameTime()));
        }
    }

    public record HandlerPos(BlockPos pos, IItemHandler handler) {
    }
}
