package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.items.storage.BasicStorageCell;
import appeng.items.storage.StorageTier;
import appeng.items.tools.powered.PortableCellItem;
import appeng.menu.me.common.MEStorageMenu;
import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

final class SourceCells {
    private SourceCells() {}

    static final class DriveCell extends BasicStorageCell {
        private final StorageTier tier;

        DriveCell(Properties props, StorageTier tier) {
            super(props.stacksTo(1), tier.idleDrain(), 1, 1, 1, SourceKey.TYPE);
            this.tier = tier;
        }

        // AE2 reserves one byte for the single key. Keep the full GTO payload capacity.
        @Override public int getBytes(ItemStack stack) { return 1 + (100 << (2 * (tier.index() - 1))); }
        @Override public IUpgradeInventory getUpgrades(ItemStack stack) { return UpgradeInventories.forItem(stack, 1); }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            return disassemble(level, player, hand);
        }

        @Override
        public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
            return disassemble(context.getLevel(), context.getPlayer(), context.getHand());
        }

        private InteractionResult disassemble(Level level, Player player, InteractionHand hand) {
            if (player == null || !player.isShiftKeyDown() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                ItemStack stack = player.getItemInHand(hand);
                var storage = StorageCells.getCellInventory(stack, null);
                if (storage == null || !storage.getAvailableStacks().isEmpty()) {
                    player.sendOverlayMessage(Component.translatable("ars_nouveau.source_cell.not_empty"));
                    return InteractionResult.FAIL;
                }
                player.setItemInHand(hand, ItemStack.EMPTY);
                player.getInventory().placeItemBackInInventory(tier.componentSupplier().get().getDefaultInstance());
                player.getInventory().placeItemBackInInventory(ArsAE2.HOUSING.get().getDefaultInstance());
                for (ItemStack upgrade : getUpgrades(stack)) {
                    player.getInventory().placeItemBackInInventory(upgrade);
                }
            }
            return InteractionResult.SUCCESS;
        }
    }

    static final class HandheldCell extends PortableCellItem {
        HandheldCell(Properties props, StorageTier tier) {
            super(SourceKey.TYPE, 1, MEStorageMenu.PORTABLE_FLUID_CELL_TYPE, tier, props.stacksTo(1), 0xFFFFFF);
        }

        @Override public int getBytes(ItemStack stack) { return 1 + (50 << (2 * (getTier().index() - 1))); }
        @Override public int getBytesPerType(ItemStack stack) { return 1; }
        @Override public Identifier getRecipeId() { return ArsNouveau.prefix("ae2/portable_source_cell_" + getTier().namePrefix()); }
    }

    static final class CreativeCell extends Item {
        CreativeCell(Properties props) { super(props.stacksTo(1)); }
    }

    static final ICellHandler CREATIVE_HANDLER = new ICellHandler() {
        @Override public boolean isCell(ItemStack stack) { return stack.getItem() instanceof CreativeCell; }

        @Override
        public StorageCell getCellInventory(ItemStack stack, ISaveProvider saveProvider) {
            // AE2 can query handlers directly without calling isCell first.
            if (!isCell(stack)) return null;
            return new StorageCell() {
                // The pack's AE2 fork queries these methods. Upstream AE2 lacks them.
                public boolean isInfinite() { return true; }
                public boolean isInfinite(AEKey key) { return key == SourceKey.INSTANCE; }
                @Override public long insert(AEKey key, long amount, Actionable mode, IActionSource action) {
                    return key == SourceKey.INSTANCE ? amount : 0;
                }
                @Override public long extract(AEKey key, long amount, Actionable mode, IActionSource action) {
                    return key == SourceKey.INSTANCE ? amount : 0;
                }
                @Override public void getAvailableStacks(KeyCounter out) { out.add(SourceKey.INSTANCE, Integer.MAX_VALUE); }
                @Override public CellState getStatus() { return CellState.NOT_EMPTY; }
                @Override public double getIdleDrain() { return 0; }
                @Override public Component getDescription() { return stack.getHoverName(); }
                @Override public void persist() {}
            };
        }
    };
}
