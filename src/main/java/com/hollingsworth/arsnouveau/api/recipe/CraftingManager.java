package com.hollingsworth.arsnouveau.api.recipe;

import com.hollingsworth.arsnouveau.common.block.tile.WixieCauldronTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class CraftingManager {
    public ItemStack outputStack;
    // Stacks still needed to craft
    public List<ItemStack> neededItems;
    // Items that are left over after crafting, like buckets
    public List<ItemStack> remainingItems;
    public boolean craftCompleted;

    public CraftingManager() {
        outputStack = ItemStack.EMPTY;
        neededItems = new ArrayList<>();
        remainingItems = new ArrayList<>();
    }

    public CraftingManager(ItemStack outputStack, List<ItemStack> neededItems) {
        this.remainingItems = getContainerItems(neededItems);
        this.outputStack = outputStack;
        this.neededItems = new ArrayList<>(neededItems);
    }

    List<ItemStack> getContainerItems(List<ItemStack> items) {
        List<ItemStack> remaining = new ArrayList<>();
        for(ItemStack item : items) {
            ItemStackTemplate remainder = item.getCraftingRemainder();
            if (remainder != null) {
                remaining.add(remainder.create());
            }
        }

        return remaining;
    }

    public ItemStack getNextItem() {
        return !neededItems.isEmpty() ? neededItems.get(0) : ItemStack.EMPTY;
    }

    public boolean giveItem(Item i) {
        if (canBeCompleted())
            return false;

        ItemStack stackToRemove = ItemStack.EMPTY;
        for (ItemStack stack : neededItems) {
            if (stack.getItem() == i) {
                stackToRemove = stack;
                break;
            }
        }
        return neededItems.remove(stackToRemove);
    }

    public boolean canBeCompleted() {
        return !isCraftInvalid() && neededItems.isEmpty();
    }

    public boolean isCraftCompleted(){
        return isCraftInvalid() || craftCompleted;
    }

    public boolean isCraftInvalid(){
        return outputStack.isEmpty();
    }

    public void completeCraft(WixieCauldronTile tile){
        Level level = tile.getLevel();
        BlockPos worldPosition = tile.getBlockPos();

        if(!outputStack.isEmpty()){
            level.addFreshEntity(new ItemEntity(level, worldPosition.getX(), worldPosition.getY() + 1.0, worldPosition.getZ(), outputStack.copy()));
        }
        for (ItemStack i : remainingItems) {
            if(!i.isEmpty()) {
                level.addFreshEntity(new ItemEntity(level, worldPosition.getX(), worldPosition.getY() + 1.0, worldPosition.getZ(), i.copy()));
            }
        }
        tile.hasSource = false;
        tile.onCraftingComplete();
        this.craftCompleted = true;
    }

    public void write(ValueOutput tag) {
        if(!outputStack.isEmpty()) {
            tag.store("output_stack", ItemStack.CODEC, outputStack);
        }
        writeItems(tag, "progress", neededItems);
        writeItems(tag, "refund", remainingItems);
        tag.putBoolean("completed", craftCompleted);
    }

    public void read(ValueInput tag) {
        outputStack = tag.read("output_stack", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        neededItems = readItems(tag, "progress");
        remainingItems = readItems(tag, "refund");
        craftCompleted = tag.getBooleanOr("completed", false);
    }

    public static CraftingManager fromTag(ValueInput tag) {
        CraftingManager craftingManager = tag.getBooleanOr("isPotion", false) ? new PotionCraftingManager() : new CraftingManager();
        craftingManager.read(tag);
        return craftingManager;
    }

    private static List<ItemStack> readItems(ValueInput tag, String prefix) {
        List<ItemStack> items = new ArrayList<>();
        ValueInput entries = tag.childOrEmpty(prefix + "_tag");
        for (int index = 0; index < entries.getIntOr("itemsSize", 0); index++) {
            entries.read(prefix + "_" + index, ItemStack.CODEC).ifPresent(items::add);
        }
        return items;
    }

    private static void writeItems(ValueOutput tag, String prefix, List<ItemStack> items) {
        ValueOutput entries = tag.child(prefix + "_tag");
        int index = 0;
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                entries.store(prefix + "_" + index++, ItemStack.CODEC, item);
            }
        }
        entries.putInt("itemsSize", index);
    }
}
