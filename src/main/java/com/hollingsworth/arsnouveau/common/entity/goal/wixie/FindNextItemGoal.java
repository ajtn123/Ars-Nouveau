package com.hollingsworth.arsnouveau.common.entity.goal.wixie;

import com.hollingsworth.arsnouveau.api.event.EventQueue;
import com.hollingsworth.arsnouveau.api.event.FlyingItemEvent;
import com.hollingsworth.arsnouveau.api.item.inv.ItemTransfer;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.api.util.NearbyPlayerCache;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.block.tile.WixieCauldronTile;
import com.hollingsworth.arsnouveau.common.entity.EntityFlyingItem;
import com.hollingsworth.arsnouveau.common.entity.EntityWixie;
import com.hollingsworth.arsnouveau.common.entity.goal.ExtendedRangeGoal;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketAnimEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class FindNextItemGoal extends ExtendedRangeGoal {
    EntityWixie wixie;
    BlockPos movePos;
    boolean found;

    public FindNextItemGoal(EntityWixie wixie) {
        super(10);
        this.wixie = wixie;
        this.setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
    }

    @Override
    public void start() {
        super.start();
        movePos = null;
        Level world = wixie.level();
        if (!(world.getBlockEntity(wixie.cauldronPos) instanceof WixieCauldronTile tile)) {
            found = true;
            return;
        }
        ItemStack getStack = tile.craftManager.getNextItem();
        if (getStack.isEmpty()) {
            found = true;
            return;
        }
        found = true;
        for (LinkedInventory inventory : linkedInventories(tile)) {
            var handler = inventory.handler();
            for (int slot = 0; slot < handler.size(); slot++) {
                var resource = handler.getResource(slot);
                if (resource.getItem() == getStack.getItem() && ItemTransfer.countExtractable(handler, slot, resource, 1) == 1) {
                    movePos = inventory.pos();
                    this.startDistance = BlockUtil.distanceFrom(wixie.position(), movePos);
                    found = false;
                    return;
                }
            }
        }
        wixie.inventoryBackoff = 60;
    }

    @Override
    public boolean canUse() {
        if (wixie.cauldronPos == null)
            return false;
        BlockEntity tileEntity = wixie.level().getBlockEntity(wixie.cauldronPos);
        if (!(tileEntity instanceof WixieCauldronTile cauldronTile))
            return false;

        boolean canStart = wixie.inventoryBackoff == 0
                && cauldronTile.hasSource
                && !cauldronTile.isCraftingDone()
                && !cauldronTile.isOff
                && !cauldronTile.craftManager.getNextItem().isEmpty();
        return canStart;
    }

    @Override
    public boolean canContinueToUse() {
        return !found;
    }

    @Override
    public void tick() {
        super.tick();

        if (!found && movePos != null && BlockUtil.distanceFrom(wixie.position(), Vec3.atCenterOf(movePos)) < 1.3 + this.extendedRange) {

            if (wixie.level() instanceof ServerLevel world && world.getBlockEntity(wixie.cauldronPos) instanceof WixieCauldronTile tile) {
                collectIngredients(world, tile);
            }
            found = true;
            return;
        }

        if (movePos != null && !found) {
            setPath(movePos.getX(), movePos.getY() + 1, movePos.getZ(), 1.2D);
        }
    }

    private void collectIngredients(ServerLevel world, WixieCauldronTile tile) {
        List<LinkedInventory> inventories = linkedInventories(tile);
        int collected = 0;
        ingredients:
        for (ItemStack needed : List.copyOf(tile.craftManager.neededItems)) {
            for (LinkedInventory inventory : inventories) {
                var handler = inventory.handler();
                for (int slot = 0; slot < handler.size(); slot++) {
                    var resource = handler.getResource(slot);
                    if (resource.getItem() != needed.getItem()) {
                        continue;
                    }
                    ItemStack taken = ItemTransfer.takeOne(handler, slot, resource,
                            stack -> tile.craftManager.giveItem(stack.getItem()));
                    if (!taken.isEmpty()) {
                        spawnFlyingItem(world, tile.getBlockPos(), inventory.pos(), taken, 1 + 3 * collected++);
                        continue ingredients;
                    }
                }
            }
        }
        if (collected > 0) {
            tile.updateBlock();
            Networking.sendToNearbyClient(world, wixie, new PacketAnimEntity(wixie.getId(), EntityWixie.Animations.SUMMON_ITEM.ordinal()));
        }
        wixie.inventoryBackoff = 60;
    }

    private static List<LinkedInventory> linkedInventories(WixieCauldronTile tile) {
        List<LinkedInventory> inventories = new ArrayList<>();
        for (BlockPos pos : tile.getInventories()) {
            var handler = tile.getLevel().getCapability(Capabilities.Item.BLOCK, pos, null);
            if (handler != null) {
                inventories.add(new LinkedInventory(pos, handler));
            }
        }
        return inventories;
    }

    private record LinkedInventory(BlockPos pos, ResourceHandler<ItemResource> handler) {
    }

    public void spawnFlyingItem(ServerLevel level, BlockPos worldPosition, BlockPos from, ItemStack stack, int delay) {
        if(!NearbyPlayerCache.isPlayerNearby(worldPosition, level, 64)){
            return;
        }
        BlockPos above = from.above();
        EntityFlyingItem flyingItem = new EntityFlyingItem(level,
                new Vec3(above.getX() + 0.5, above.getY(), above.getZ() + 0.5).add(ParticleUtil.inRange(-0.25, 0.25), 0, ParticleUtil.inRange(-0.25, 0.25)),
                new Vec3(worldPosition.getX() + 0.5, worldPosition.getY(), worldPosition.getZ() + 0.5).add(ParticleUtil.inRange(-0.25, 0.25), 0, ParticleUtil.inRange(-0.25, 0.25)));
        flyingItem.getEntityData().set(EntityFlyingItem.HELD_ITEM, stack.copy());
        EventQueue.getServerInstance().addEvent(new FlyingItemEvent(level, flyingItem, delay));
    }


    public void setPath(double x, double y, double z, double speedIn) {
        wixie.getNavigation().moveTo(wixie.getNavigation().createPath(x + 0.5, y + 0.5, z + 0.5, 0), speedIn);
    }

}
