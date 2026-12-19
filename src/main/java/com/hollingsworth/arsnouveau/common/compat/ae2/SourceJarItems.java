package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;
import com.hollingsworth.arsnouveau.common.block.CreativeSourceJar;
import com.hollingsworth.arsnouveau.common.block.LargeSourceJar;
import com.hollingsworth.arsnouveau.common.block.SourceJar;
import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

final class SourceJarItems implements ContainerItemStrategy<SourceKey, SourceJarItems.Context> {
    private static long capacity(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) return 0;
        if (item.getBlock() instanceof LargeSourceJar jar) return jar.unitCapacity();
        return item.getBlock() instanceof SourceJar jar ? jar.capacity() : 0;
    }

    private static boolean creative(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof CreativeSourceJar;
    }

    private static long stored(ItemStack stack) {
        return creative(stack) ? capacity(stack) : Math.clamp(BlockFillContents.getLong(stack), 0, capacity(stack));
    }

    @Override
    public @Nullable GenericStack getContainedStack(ItemStack stack) {
        return capacity(stack) == 0 ? null : new GenericStack(SourceKey.INSTANCE, stored(stack));
    }

    @Override
    public @Nullable Context findCarriedContext(Player player, AbstractContainerMenu menu) {
        return capacity(menu.getCarried()) == 0 ? null : new Context(player, menu, -1);
    }

    @Override
    public @Nullable Context findPlayerSlotContext(Player player, int slot) {
        return capacity(player.getInventory().getItem(slot)) == 0 ? null : new Context(player, null, slot);
    }

    @Override
    public long extract(Context context, SourceKey key, long amount, Actionable mode) {
        ItemStack stack = context.stack();
        long stored = stored(stack);
        long extracted = Math.min(Math.max(0, amount), stored);
        if (extracted > 0 && mode == Actionable.MODULATE && !creative(stack)) {
            context.replaceOne(stored - extracted);
        }
        return extracted;
    }

    @Override
    public long insert(Context context, SourceKey key, long amount, Actionable mode) {
        ItemStack stack = context.stack();
        long stored = stored(stack);
        long inserted = Math.min(Math.max(0, amount), capacity(stack) - stored);
        if (inserted > 0 && mode == Actionable.MODULATE) {
            context.replaceOne(stored + inserted);
        }
        return inserted;
    }

    @Override public void playFillSound(Player player, SourceKey key) {}
    @Override public void playEmptySound(Player player, SourceKey key) {}
    @Override public @Nullable GenericStack getExtractableContent(Context context) { return getContainedStack(context.stack()); }

    record Context(Player player, @Nullable AbstractContainerMenu menu, int slot) {
        ItemStack stack() { return menu == null ? player.getInventory().getItem(slot) : menu.getCarried(); }

        void replaceOne(long amount) {
            var original = stack();
            var replacement = original.split(1);
            replacement.set(DataComponentRegistry.BLOCK_FILL_CONTENTS, new BlockFillContents(amount));
            if (!original.isEmpty()) {
                player.getInventory().placeItemBackInInventory(replacement);
            } else if (menu != null) {
                menu.setCarried(replacement);
            } else {
                player.getInventory().setItem(slot, replacement);
            }
        }
    }
}
