package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.AECapabilities;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.hollingsworth.arsnouveau.common.block.tile.ScribesTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class ScribesNetworkSource {
    private ScribesNetworkSource() {}

    public static void takeFromNearbyStorage(ScribesTile table) {
        Level level = table.getLevel();
        if (level == null || level.isClientSide() || table.recipe == null || table.getRemainingRequired().isEmpty()) {
            return;
        }
        for (BlockPos pos : table.nearbyIngredientPositions()) {
            if (!level.isLoaded(pos) || level.getBlockEntity(pos) == null) {
                continue;
            }
            MEStorage storage = storageAt(level, pos);
            if (storage != null) {
                takeIngredient(table, level, storage);
                return;
            }
        }
    }

    private static @Nullable MEStorage storageAt(Level level, BlockPos pos) {
        var host = level.getCapability(AECapabilities.IN_WORLD_GRID_NODE_HOST, pos);
        if (host != null) {
            for (Direction side : Direction.values()) {
                var node = host.getGridNode(side);
                if (node != null && node.isActive() && node.getGrid() != null) {
                    return node.getGrid().getStorageService().getInventory();
                }
            }
        }
        MEStorage unsided = level.getCapability(AECapabilities.ME_STORAGE, pos, null);
        if (unsided != null) {
            return unsided;
        }
        for (Direction side : Direction.values()) {
            MEStorage sided = level.getCapability(AECapabilities.ME_STORAGE, pos, side);
            if (sided != null) {
                return sided;
            }
        }
        return null;
    }

    private static void takeIngredient(ScribesTile table, Level level, MEStorage storage) {
        var actionSource = IActionSource.empty();
        for (var stored : storage.getAvailableStacks()) {
            if (stored.getLongValue() <= 0 || !(stored.getKey() instanceof AEItemKey item) || !table.canConsumeItemstack(item.getReadOnlyStack())) {
                continue;
            }
            if (storage.extract(item, 1, Actionable.MODULATE, actionSource) != 1) {
                continue;
            }
            if (!table.consumeStack(item.toStack(1)) && storage.insert(item, 1, Actionable.MODULATE, actionSource) != 1) {
                BlockPos at = table.getBlockPos();
                Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, item.toStack(1));
            }
            return;
        }
    }
}
