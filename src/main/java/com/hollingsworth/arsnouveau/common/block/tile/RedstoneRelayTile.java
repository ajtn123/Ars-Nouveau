package com.hollingsworth.arsnouveau.common.block.tile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.hollingsworth.arsnouveau.api.client.ITooltipProvider;
import com.hollingsworth.arsnouveau.api.item.IWandable;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.block.ITickable;
import com.hollingsworth.arsnouveau.common.items.DominionWand;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

public class RedstoneRelayTile extends ModdedTile implements IWandable, ITooltipProvider, ITickable, GeoBlockEntity {
    public List<BlockPos> poweredFrom = new ArrayList<>();
    public List<BlockPos> powering = new ArrayList<>();

    private int localPower;
    private int powerFromParentRelays;
    private int currentPower;

    private @Nullable BlockPos currentParent;
    boolean updateListeners;

    public RedstoneRelayTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.REDSTONE_RELAY_TILE.get(), pos, state);
    }

    public int getOutputPower(){
        return currentPower;
    }

    @Override
    public void tick() {

        if(!level.isClientSide() && updateListeners){
            // force update a tick later to account for connection checks
            calculateNewPower();
            updateListeners = false;
        }
    }

    public void onParentPowerChange(BlockPos pos, int newParentPower){
        if(!this.poweredFrom.contains(pos)){
            level.updateNeighborsAt(worldPosition, BlockRegistry.REDSTONE_RELAY.get());
            return;
        }
        if(pos.equals(currentParent)){
            powerFromParentRelays = newParentPower;
            calculateNewPower();
        }else if (newParentPower > powerFromParentRelays){
            currentParent = pos.immutable();
            powerFromParentRelays = newParentPower;
            calculateNewPower();
        }

        level.updateNeighborsAt(worldPosition, BlockRegistry.REDSTONE_RELAY.get());
    }

    public void calculateNewPower(){
        if(level.isClientSide()){
            return;
        }
        int oldPower = currentPower;
        int newPower = localPower;

        for(BlockPos pos : poweredFrom){
            if(!level.isLoaded(pos)){
                continue;
            }
            if(level.getBlockEntity(pos) instanceof RedstoneRelayTile redstoneRelayTile){
                if(redstoneRelayTile.getOutputPower() > localPower){
                    newPower = redstoneRelayTile.getOutputPower();
                    currentParent = pos.immutable();
                    powerFromParentRelays = redstoneRelayTile.getOutputPower();
                }
            }
        }

        if(newPower != oldPower){
            setNewPower(newPower);
        }
    }

    protected void setNewPower(int power){
        this.currentPower = power;
        if(!level.getBlockState(worldPosition).hasProperty(BlockRegistry.REDSTONE_RELAY.get().POWER))
            return;
        this.level.setBlock(worldPosition, level.getBlockState(worldPosition).setValue(BlockRegistry.REDSTONE_RELAY.get().POWER, power), 3);
        updateBlock();
        level.updateNeighborsAt(worldPosition, BlockRegistry.REDSTONE_RELAY.get());
        updateListeners();

    }

    @Override
    public boolean updateBlock() {
        return super.updateBlock();
    }

    public void updateListeners(){
        for(BlockPos pos : powering){
            if(!level.isLoaded(pos)){
                continue;
            }
            if(level.getBlockEntity(pos) instanceof RedstoneRelayTile redstoneRelayTile){
                redstoneRelayTile.onParentPowerChange(worldPosition, currentPower);
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (!(level instanceof ServerLevel server)) return;
        for (BlockPos child : List.copyOf(powering)) {
            if (server.getBlockEntity(child) instanceof RedstoneRelayTile relay) {
                relay.onParentRemoved(pos);
            }
        }
    }

    public void onParentRemoved(BlockPos pos){
        poweredFrom.remove(pos);
        updateBlock();
        if(currentParent != null && currentParent.equals(pos)){
            calculateNewPower();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    @Override
    public void onLocalConnectionLast(@Nullable BlockPos storedPos, @Nullable Direction connectionFace,
            @Nullable LivingEntity storedEntity, Player playerEntity) {
        if (storedPos == null || level.isClientSide() || storedPos.equals(getBlockPos()) || !(level.getBlockEntity(storedPos) instanceof RedstoneRelayTile))
            return;

        if (BlockUtil.distanceFrom(storedPos, this.worldPosition) <= getMaxDistance()) {
            storedPos = storedPos.immutable();
            if(this.poweredFrom.contains(storedPos)){
                this.poweredFrom.remove(storedPos);
            } else {
                this.poweredFrom.add(storedPos);
            }
            updateListeners = true;
            updateBlock();
        }
    }

    public int getMaxDistance(){
        return 30;
    }

    @Override
    public void onLocalConnectionFirst(@javax.annotation.Nullable BlockPos storedPos,
            @javax.annotation.Nullable Direction connectionFace, @javax.annotation.Nullable LivingEntity storedEntity,
            Player playerEntity) {
        if (storedPos == null || level.isClientSide() || storedPos.equals(getBlockPos()) || !(level.getBlockEntity(storedPos) instanceof RedstoneRelayTile))
            return;

        if (BlockUtil.distanceFrom(storedPos, this.worldPosition) <= getMaxDistance()) {
            storedPos = storedPos.immutable();
            if(this.powering.contains(storedPos)){
                PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.connections.remove", DominionWand.getPosString(storedPos)));
                this.powering.remove(storedPos);
            } else {
                PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.connections.send", DominionWand.getPosString(storedPos)));
                this.powering.add(storedPos);
                ParticleUtil.beam(storedPos, worldPosition, level);
            }
            updateListeners = true;
            updateBlock();
        } else {
            PortUtil.sendMessage(playerEntity, Component.translatable("ars_nouveau.connections.fail"));
        }
    }

    @Override
    public void loadAdditional(ValueInput pTag) {
        super.loadAdditional(pTag);
        poweredFrom = new ArrayList<>();
        powering = new ArrayList<>();
        currentParent = null;
        for (ValueInput child : pTag.childrenListOrEmpty("poweredFrom")) {
            poweredFrom.add(BlockPos.of(child.getLongOr("pos", 0L)));
        }
        for (ValueInput child : pTag.childrenListOrEmpty("powering")) {
            powering.add(BlockPos.of(child.getLongOr("pos", 0L)));
        }

        localPower = pTag.getIntOr("localPower", 0);
        currentPower = pTag.getIntOr("currentPower", 0);
        powerFromParentRelays = pTag.getIntOr("powerFromParentRelays", 0);
        if(pTag.keySet().contains("currentParent")){
            currentParent = BlockPos.of(pTag.getLongOr("currentParent", 0L));
        }
    }

    @Override
    public void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        ValueOutput.ValueOutputList sources = tag.childrenList("poweredFrom");
        for (BlockPos pos : poweredFrom) {
            sources.addChild().putLong("pos", pos.asLong());
        }

        ValueOutput.ValueOutputList targets = tag.childrenList("powering");
        for (BlockPos pos : powering) {
            targets.addChild().putLong("pos", pos.asLong());
        }

        tag.putInt("localPower", localPower);
        tag.putInt("currentPower", currentPower);
        tag.putInt("powerFromParentRelays", powerFromParentRelays);
        if(currentParent != null){
            tag.putLong("currentParent", currentParent.asLong());
        }
    }

    public int getLocalPower() {
        return localPower;
    }

    public void setLocalPower(int newLocalPower) {
        if(level.isClientSide()){
            return;
        }
        if(newLocalPower != localPower) {
            this.localPower = newLocalPower;
            calculateNewPower();
        }
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("ars_nouveau.redstone_relay.power", currentPower));
        if (powering.isEmpty()) {
            tooltip.add(Component.translatable("ars_nouveau.relay.no_to"));
        } else {
            tooltip.add(Component.translatable("ars_nouveau.relay.one_to", powering.size()));
        }
        if (poweredFrom.isEmpty()) {
            tooltip.add(Component.translatable("ars_nouveau.relay.no_from"));
        } else {
            tooltip.add(Component.translatable("ars_nouveau.powered_from", poweredFrom.size()));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>("rotate_controller", 0, this::idlePredicate));
        data.add(new AnimationController<>("float_controller", 0, this::floatPredicate));

    }
    AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    private <P extends GeoAnimatable> PlayState idlePredicate(AnimationTest<P> event) {
        event.controller().setAnimation(RawAnimation.begin().thenPlay("floating"));
        return PlayState.CONTINUE;
    }

    private <P extends GeoAnimatable> PlayState floatPredicate(AnimationTest<P> event) {
        event.controller().setAnimation(RawAnimation.begin().thenPlay("rotating"));
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

}
