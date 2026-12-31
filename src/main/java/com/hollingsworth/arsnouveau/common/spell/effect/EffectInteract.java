package com.hollingsworth.arsnouveau.common.spell.effect;

import net.minecraft.world.phys.Vec3;
import com.hollingsworth.arsnouveau.api.ANFakePlayer;
import com.hollingsworth.arsnouveau.api.item.inv.ExtractedStack;
import com.hollingsworth.arsnouveau.api.item.inv.InventoryManager;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.common.datagen.BlockTagProvider;
import com.hollingsworth.arsnouveau.common.lib.GlyphLib;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentSensitive;
import com.hollingsworth.arsnouveau.common.spell.method.MethodTouch;
import com.hollingsworth.arsnouveau.common.util.RemoteMenuAccess;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EffectInteract extends AbstractEffect {
    public static EffectInteract INSTANCE = new EffectInteract();

    private EffectInteract() {
        super(GlyphLib.EffectInteractID, "Interact");
    }

    @Override
    public void onResolveEntity(EntityHitResult rayTraceResult, Level world,@NotNull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        Entity e = rayTraceResult.getEntity();
        Player player = getPlayer(shooter, (ServerLevel) world);
        if (!isRealPlayer(shooter)) {
            InventoryManager manager = spellContext.getCaster().getInvManager();
            player = setupFakeInventory(spellContext, world);
            try {
                useOnEntity(player, spellStats, e);
            } finally {
                returnFakeInventory(player, manager, world, e.blockPosition());
            }
        }else {
            useOnEntity(player, spellStats, e);
        }
    }

    public InteractionHand getHand(Player player) {
        return player instanceof ANFakePlayer ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    public boolean handleBucket(ItemStack item, BucketItem bucket, Player player, BlockState state, Level world, BlockPos pos, BlockHitResult rayTraceResult, InteractionHand hand) {
        if (bucket.content == Fluids.EMPTY) {
            boolean isBucketPickup = state.getBlock() instanceof BucketPickup && world.getFluidState(pos) != Fluids.EMPTY.defaultFluidState();
            BlockPos target = isBucketPickup ? pos : pos.relative(rayTraceResult.getDirection());
            if (world.getFluidState(target) == Fluids.EMPTY.defaultFluidState()) {
                return false;
            }
            BlockState targetState = world.getBlockState(target);
            if (!(targetState.getBlock() instanceof BucketPickup bp)) {
                return false;
            }
            ItemStack pickup = bp.pickupBlock(player, world, target, targetState);
            if (!pickup.isEmpty() && !player.getAbilities().instabuild) {
                bp.getPickupSound(targetState).ifPresent(sound -> player.playSound(sound, 1.0F, 1.0F));
                world.gameEvent(player, GameEvent.FLUID_PICKUP, target);
                ItemStack result = ItemUtils.createFilledResult(item, player, pickup);

                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, item);
                }

                player.awardStat(Stats.ITEM_USED.get(bucket));
                if(player.getItemInHand(hand).isEmpty()){
                    player.setItemInHand(hand, result);
                }else{
                    if(!player.addItem(result)){
                        player.level.addFreshEntity(new ItemEntity(player.level, player.getX(), player.getY(), player.getZ(), result));
                    }
                }
            }
            return !pickup.isEmpty();

        }
        boolean placed = bucket.emptyContents(player, world, pos, rayTraceResult, item);
        if (placed) {
            if (!player.getAbilities().instabuild) {
                ItemStack result = ItemUtils.createFilledResult(item, player, new ItemStack(Items.BUCKET));
                if(player.getItemInHand(hand).isEmpty()){
                    player.setItemInHand(hand, result);
                }else{
                    if(!player.addItem(result)){
                        player.level.addFreshEntity(new ItemEntity(player.level, player.getX(), player.getY(), player.getZ(), result));
                    }
                }
            }
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, item);
            }
            player.awardStat(Stats.ITEM_USED.get(bucket));
        }
        return placed;
    }

    public void useOnEntity(Player player, SpellStats spellStats, Entity target) {
        if (spellStats.isSensitive()) {
            ItemStack item = player.getItemInHand(getHand(player));
            if(target instanceof  LivingEntity livingEntity) {
                InteractionResult res = item.interactLivingEntity(player, livingEntity, getHand(player));
                if (res != InteractionResult.SUCCESS) {
                    target.interact(player, getHand(player), target.position());
                }
            }else{
                target.interact(player, getHand(player), target.position());
            }
        } else {
            player.interactOn(target, InteractionHand.MAIN_HAND, Vec3.ZERO);
        }
    }

    public void useOnBlock(Player player, SpellStats spellStats, BlockPos blockpos, BlockState blockstate, Level pLevel, BlockHitResult pHitResult) {
        var pPlayer = (ServerPlayer) player;
        InteractionHand pHand = spellStats.isSensitive() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        InteractionResult iteminteractionresult = blockstate.useItemOn(pPlayer.getItemInHand(pHand), pLevel, pPlayer, pHand, pHitResult);

        if (itemstack.getItem() instanceof BucketItem bucket) {
            handleBucket(itemstack, bucket, player, blockstate, pLevel, blockpos, pHitResult, getHand(player));
            return;
        }

        if (iteminteractionresult.consumesAction()) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(pPlayer, blockpos, itemstack);
        }

        if (iteminteractionresult == InteractionResult.TRY_WITH_EMPTY_HAND && pHand == InteractionHand.MAIN_HAND) {
            InteractionResult interactionresult = blockstate.useWithoutItem(pLevel, pPlayer, pHitResult);
            if (interactionresult.consumesAction()) {
                CriteriaTriggers.DEFAULT_BLOCK_USE.trigger(pPlayer, blockpos);
            }
        }

    }

    @Override
    public void onResolveBlock(BlockHitResult hit, Level world,@NotNull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver) {
        BlockPos blockPos = hit.getBlockPos();
        if (!(world instanceof ServerLevel serverLevel) || !serverLevel.isLoaded(blockPos)) {
            return;
        }
        BlockState blockState = world.getBlockState(blockPos);
        if (!BlockUtil.destroyRespectsClaim(getPlayer(shooter, serverLevel), world, blockPos))
            return;
        if(blockState.is(BlockTagProvider.INTERACT_BLACKLIST)){
            return;
        }
        boolean turretTouch = resolver.castType == MethodTouch.INSTANCE && spellContext.getCaster().getCasterType() == SpellContext.CasterType.TURRET;
        BlockHitResult rayTraceResult = centerSyntheticHit(hit, blockState, world, turretTouch);
        if (shooter instanceof ServerPlayer caster && isRealPlayer(caster)) {
            RemoteMenuAccess.interact(caster, serverLevel, blockPos,
                    () -> useOnBlock(caster, spellStats, blockPos, blockState, world, rayTraceResult));
        }else{
            InventoryManager manager = spellContext.getCaster().getInvManager();
            Player player = setupFakeInventory(spellContext, world);
            try {
                useOnBlock(player, spellStats, blockPos, blockState, world, rayTraceResult);
            } finally {
                returnFakeInventory(player, manager, world, rayTraceResult.getBlockPos());
            }
        }
    }

    private static BlockHitResult centerSyntheticHit(BlockHitResult hit, BlockState state, Level level, boolean turretTouch) {
        BlockPos pos = hit.getBlockPos();
        VoxelShape shape = state.getShape(level, pos);
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        if (!turretTouch && (shape.isEmpty() || shape.toAabbs().stream().anyMatch(box -> box.inflate(0.001).contains(local)))) {
            return hit;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        BlockHitResult onShape = shape.clip(center.relative(hit.getDirection(), 1.0), center, pos);
        return onShape != null ? onShape : new BlockHitResult(center.relative(hit.getDirection(), 0.5), hit.getDirection(), pos, false);
    }

    // Hands everything back to the caster. The fake player is shared, so it is emptied before the items move on.
    private static void returnFakeInventory(Player player, InventoryManager manager, Level level, BlockPos dropPos) {
        List<ItemStack> items = new ArrayList<>(player.getInventory().getNonEquipmentItems());
        items.add(player.getOffhandItem());
        player.getInventory().clearContent();
        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                manager.insertOrDrop(stack, level, dropPos);
            }
        }
    }

    public FakePlayer setupFakeInventory(SpellContext context, Level level){
        InventoryManager manager = context.getCaster().getInvManager();
        ANFakePlayer player = ANFakePlayer.getPlayer((ServerLevel) level);
        player.inventory.clearContent();
        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        ExtractedStack stack = manager.extractItem(i -> !i.isEmpty(), 1);
        if(!stack.isEmpty()){
            player.setItemSlot(EquipmentSlot.MAINHAND, stack.getStack().copy());
        }
        return player;
    }

   @NotNull
    @Override
    public Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentSensitive.INSTANCE);
    }

    @Override
    protected void addDefaultAugmentLimits(Map<Identifier, Integer> defaults) {
        super.addDefaultAugmentLimits(defaults);
        defaults.put(AugmentSensitive.INSTANCE.getRegistryName(), 1);
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        map.put(AugmentSensitive.INSTANCE, "Will interact with your off-hand item.");
    }

    @Override
    public String getBookDescription() {
        return "Interacts with blocks or entities as if it were a player. Useful for reaching levers, chests, or animals. Sensitive will use your off-hand item on the block or entity.";
    }

    @Override
    public int getDefaultManaCost() {
        return 10;
    }

   @NotNull
    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(SpellSchools.MANIPULATION);
    }
}
