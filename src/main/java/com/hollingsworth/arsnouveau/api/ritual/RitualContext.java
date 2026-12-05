package com.hollingsworth.arsnouveau.api.ritual;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class RitualContext {
    public int progress;
    public boolean isDone;
    public boolean isStarted;
    public boolean needsSourceToRun; // Marks the last time mana was consumed or added.
    public List<ItemStack> consumedItems;

    public RitualContext() {
        progress = 0;
        isDone = false;
        this.isStarted = false;
        consumedItems = new ArrayList<>();
        needsSourceToRun = false;
    }


    public void write(ValueOutput output) {
        output.putInt("progress", progress);
        output.putBoolean("complete", isDone);
        output.putBoolean("started", isStarted);
        output.putBoolean("needsMana", needsSourceToRun);
        var items = output.list("items", ItemStack.CODEC);
        consumedItems.stream().filter(stack -> !stack.isEmpty()).forEachOrdered(items::add);
    }

    public static RitualContext read(ValueInput input) {
        RitualContext context = new RitualContext();
        context.progress = input.getIntOr("progress", 0);
        context.isDone = input.getBooleanOr("complete", false);
        context.isStarted = input.getBooleanOr("started", false);
        input.listOrEmpty("items", ItemStack.CODEC).forEach(context.consumedItems::add);
        context.needsSourceToRun = input.getBooleanOr("needsMana", false);
        return context;
    }
}
