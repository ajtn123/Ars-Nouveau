package com.hollingsworth.arsnouveau.common.items;

import com.hollingsworth.arsnouveau.client.container.NumberFormatUtil;
import com.hollingsworth.arsnouveau.common.block.LargeSourceJar;
import com.hollingsworth.arsnouveau.common.block.tile.LargeSourceJarTile;
import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class LargeSourceJarItem extends ModBlockItem {
    public LargeSourceJarItem(LargeSourceJar block, Properties properties) {
        super(block, properties);
    }

    private static BlockPos bottomCenter(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (context.getClickedFace() == Direction.UP) {
            BlockPos below = pos.below();
            BlockState state = context.getLevel().getBlockState(below);
            if (state.getBlock() instanceof LargeSourceJar && state.getValue(LargeSourceJar.PART_Y) == 2) {
                return LargeSourceJar.corePos(state, below).above(2);
            }
        }
        return pos;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (!context.canPlace()) {
            return InteractionResult.FAIL;
        }
        Level level = context.getLevel();
        LargeSourceJar jar = (LargeSourceJar) getBlock();
        BlockPos bottom = bottomCenter(context);
        BlockPos core = bottom.above();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        var collision = CollisionContext.placementContext(player);
        List<PartPlacement> placement = new ArrayList<>(27);

        for (BlockPos pos : BlockPos.betweenClosed(bottom.north().west(), bottom.south().east().above(2))) {
            BlockState part = jar.partState(pos.getX() - bottom.getX() + 1, pos.getY() - bottom.getY(), pos.getZ() - bottom.getZ() + 1);
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.isLoaded(pos)
                    || player != null && (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, stack))) {
                return InteractionResult.FAIL;
            }
            BlockState replaced = level.getBlockState(pos);
            if (!replaced.canBeReplaced(BlockPlaceContext.at(context, pos, Direction.UP))
                    || !level.isUnobstructed(part, pos, collision)) {
                return InteractionResult.FAIL;
            }
            placement.add(new PartPlacement(pos.immutable(), jar.withJoined(level, pos, part), replaced));
        }

        if (level instanceof ServerLevel server) {
            // Place the unit before sending neighbour updates from its 27 parts.
            int placed = 0;
            for (PartPlacement part : placement) {
                if (!server.setBlock(part.pos(), part.state(), Block.UPDATE_CLIENTS)) {
                    for (PartPlacement rollback : placement.subList(0, placed).reversed()) {
                        server.setBlock(rollback.pos(), rollback.replaced(), Block.UPDATE_CLIENTS);
                    }
                    return InteractionResult.FAIL;
                }
                placed++;
            }
            if (!(server.getBlockEntity(core) instanceof LargeSourceJarTile tile)) {
                for (PartPlacement rollback : placement.reversed()) {
                    server.setBlock(rollback.pos(), rollback.replaced(), Block.UPDATE_CLIENTS);
                }
                return InteractionResult.FAIL;
            }
            tile.initializeUnit(BlockFillContents.getLong(stack));
            for (PartPlacement part : placement) {
                server.updateNeighborsAt(part.pos(), jar);
            }
            var state = server.getBlockState(core);
            var sound = state.getSoundType(server, core, player);
            server.playSound(player, core, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
            server.gameEvent(GameEvent.BLOCK_PLACE, core, GameEvent.Context.of(player, state));
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, core, stack);
            }
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendItemDetails(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> lines, TooltipFlag flag) {
        super.appendItemDetails(stack, context, display, lines, flag);
        lines.accept(Component.translatable("ars_nouveau.large_source_jar.capacity", NumberFormatUtil.exact(((LargeSourceJar) getBlock()).unitCapacity())).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable("ars_nouveau.large_source_jar.stacking", 3, 3, 3).withStyle(ChatFormatting.GRAY));
        long source = BlockFillContents.getLong(stack);
        if (source > 0) {
            lines.accept(Component.translatable("ars_nouveau.large_source_jar.stored", NumberFormatUtil.exact(source)).withStyle(ChatFormatting.GRAY));
        }
    }

    private record PartPlacement(BlockPos pos, BlockState state, BlockState replaced) {}
}
