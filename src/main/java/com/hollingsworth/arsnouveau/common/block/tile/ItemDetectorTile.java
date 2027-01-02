package com.hollingsworth.arsnouveau.common.block.tile;

import com.hollingsworth.arsnouveau.api.client.ITooltipProvider;
import com.hollingsworth.arsnouveau.api.item.IWandable;
import com.hollingsworth.arsnouveau.api.item.inv.ItemTransfer;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.client.container.NumberFormatUtil;
import com.hollingsworth.arsnouveau.client.particle.ColorPos;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.common.block.ITickable;
import com.hollingsworth.arsnouveau.common.items.ItemScroll;
import com.hollingsworth.arsnouveau.common.items.data.ItemScrollData;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemDetectorTile extends ModdedTile implements ITickable, IWandable, ITooltipProvider {

    public BlockPos connectedPos;
    public boolean isPowered;
    public int neededCount;
    public ItemStack filterStack = ItemStack.EMPTY;
    public boolean inverted;

    public ItemDetectorTile(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
    }

    public ItemDetectorTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.ITEM_DETECTOR_TILE.get(), pos, state);
    }

    @Override
    public void tick() {
        if(level.isClientSide() || connectedPos == null || level.getGameTime() % 20 != 0){
            return;
        }
        if (level.getBlockEntity(connectedPos) == null) {
            return;
        }
        var handler = level.getCapability(Capabilities.Item.BLOCK, connectedPos, null);
        if(handler == null){
            return;
        }
        long found = 0;
        for (int slot = 0; slot < handler.size(); slot++) {
            var resource = handler.getResource(slot);
            if (filterStack.isEmpty()) {
                // Empty-filter mode counts slots the detector cannot extract from.
                found += ItemTransfer.countExtractable(handler, slot, resource, 1) == 0 ? 1 : 0;
            } else if (!resource.isEmpty() && getCountForStack(resource.toStack()) != 0) {
                int stackLimit = resource.getMaxStackSize();
                int extracted = ItemTransfer.countExtractable(handler, slot, resource, stackLimit);
                // A full extractable stack also counts bulk storage behind that slot.
                long amount = extracted == stackLimit ? handler.getAmountAsLong(slot) : extracted;
                found += Math.min(amount, (long) neededCount + 1);
            }
            if(found > neededCount){
                setReachedCount(true);
                return;
            }
        }
        setReachedCount(false);
    }

    public int getCountForStack(ItemStack stack){
        if(filterStack.getItem() instanceof ItemScroll scroll){
            ItemScroll.SortPref pref = scroll.getSortPref(stack, filterStack, EmptyResourceHandler.instance());
            if(pref != ItemScroll.SortPref.INVALID){
                return stack.getCount();
            }
        }
        if (!ItemStack.isSameItemSameComponents(stack, filterStack)) {
            return 0;
        }
        return (filterStack.isEmpty() && stack.isEmpty()) ? 1 : stack.getCount();
    }

    public void setReachedCount(boolean reachedCount){
        boolean old = isPowered;
        isPowered = reachedCount;
        if(old != isPowered){
            updateBlock();
            level.updateNeighborsAt(worldPosition, BlockRegistry.ITEM_DETECTOR.get());
        }
    }

    public boolean getPoweredState(){
        return inverted != isPowered;
    }

    public void addCount(int count){
        neededCount = (int) Math.clamp((long) neededCount + count, 0, Integer.MAX_VALUE);
        updateBlock();
    }

    public void setFilterStack(ItemStack stack){
        filterStack = stack.copy();
        updateBlock();
    }

    @Override
    public void onLocalConnectionLast(@Nullable BlockPos storedPos, @Nullable Direction connectionFace,
            @Nullable LivingEntity storedEntity, Player playerEntity) {
        if(storedPos != null){
            if(level.getBlockEntity(storedPos) == null || level.getCapability(Capabilities.Item.BLOCK, storedPos, null) == null){
                return;
            }
            if(BlockUtil.distanceFrom(storedPos, worldPosition) > 30){
                PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.storage.inv_too_far", 30));
                return;
            }
            connectedPos = storedPos.immutable();
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.item_detector.connected", storedPos.getX(), storedPos.getY(), storedPos.getZ()));
            updateBlock();
        }
    }

    @Override
    public void onWanded(Player playerEntity) {
        inverted = !inverted;
        PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.item_detector.inverted", yesNo(inverted)));
        updateBlock();
        level.updateNeighborsAt(worldPosition, BlockRegistry.ITEM_DETECTOR.get());
    }

    @Override
    public List<ColorPos> getWandHighlight(List<ColorPos> list) {
        if(connectedPos != null){
            list.add(ColorPos.centered(connectedPos, ParticleColor.FROM_HIGHLIGHT));
        }
        return list;
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        if(connectedPos != null){
            tag.putLong("connectedPos", connectedPos.asLong());
        }
        tag.putInt("neededCount", neededCount);
        if(!filterStack.isEmpty()){
            tag.store("filterStack", ItemStack.CODEC, filterStack);
        }
        tag.putBoolean("isPowered", isPowered);
        tag.putBoolean("inverted", inverted);
    }

    @Override
    protected void loadAdditional(ValueInput pTag) {
        super.loadAdditional(pTag);
        connectedPos = pTag.getLong("connectedPos").map(BlockPos::of).orElse(null);
        this.neededCount = Math.max(0, pTag.getIntOr("neededCount", 0));
        filterStack = pTag.read("filterStack", ItemStack.CODEC).orElse(ItemStack.EMPTY);

        isPowered = pTag.getBooleanOr("isPowered", false);
        inverted = pTag.getBooleanOr("inverted", false);
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("ars_nouveau.item_detector.count", (inverted ? "≤ " : "> ") + NumberFormatUtil.exact(neededCount)));
        if(filterStack.getItem() instanceof ItemScroll){
            ItemScrollData scrollData =  filterStack.getOrDefault(DataComponentRegistry.ITEM_SCROLL_DATA, new ItemScrollData(List.of()));
            for (ItemStack s : scrollData.getItems()) {
                tooltip.add(Component.translatable("ars_nouveau.item_detector.item", s.getHoverName()).withStyle(ChatFormatting.GOLD));
            }
        }else {
            tooltip.add(Component.translatable("ars_nouveau.item_detector.item", filterStack.getHoverName()).withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable("ars_nouveau.item_detector.powered", yesNo(getPoweredState())));
    }

    private static Component yesNo(boolean value) {
        return value ? CommonComponents.GUI_YES : CommonComponents.GUI_NO;
    }
}
