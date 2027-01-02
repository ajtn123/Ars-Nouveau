package com.hollingsworth.arsnouveau;

import com.hollingsworth.arsnouveau.api.item.IWandable;
import com.hollingsworth.arsnouveau.api.item.inv.CombinedHandlerInv;
import com.hollingsworth.arsnouveau.api.item.inv.FilterableItemHandler;
import com.hollingsworth.arsnouveau.api.item.inv.InventoryManager;
import com.hollingsworth.arsnouveau.api.util.InvUtil;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = ArsNouveau.MODID)
public final class InventoryTransferTest {
    private static final Identifier TRANSFER = ArsNouveau.prefix("inventory_transfer");
    private static final Identifier WAND = ArsNouveau.prefix("local_wand_connections");

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, TRANSFER, () -> InventoryTransferTest::transfer);
        event.register(Registries.TEST_FUNCTION, WAND, () -> InventoryTransferTest::wand);
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(ArsNouveau.prefix("inventory"));
        for (var id : List.of(TRANSFER, WAND)) {
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id),
                    new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 100, 0, true)));
        }
    }

    private static void transfer(GameTestHelper h) {
        var first = new ItemStacksResourceHandler(2);
        var second = new ItemStacksResourceHandler(1);
        var slots = new CombinedHandlerInv(first, second);
        var filter = new FilterableItemHandler(slots);
        var manager = new InventoryManager(List.of(filter));
        var input = new ItemStack(Items.DIAMOND, 6);
        var named = input.copy();
        named.set(DataComponents.CUSTOM_NAME, Component.literal("named"));
        first.set(1, ItemResource.of(named), 1);
        second.set(0, ItemResource.of(input), 62);

        h.assertTrue(InvUtil.insertStacked(slots, input, true).isEmpty(), "Simulated insertion must fit");
        h.assertTrue(slots.getAmountAsInt(0) == 0 && slots.getAmountAsInt(2) == 62, "Simulation changed the inventory");
        h.assertTrue(manager.insertStack(input).isEmpty() && input.getCount() == 6, "Incorrect remainder or mutated input");
        h.assertTrue(slots.getAmountAsInt(0) == 4 && slots.getAmountAsInt(2) == 64, "Existing stacks should fill first");
        h.assertTrue(InvUtil.extract(slots, 2, 5, true).getCount() == 5 && slots.getAmountAsInt(2) == 64,
                "Simulated extraction changed a slot");
        var extracted = manager.extractAllFromHandler(filter, input, 9);
        h.assertTrue(extracted.getExtracted().getCount() == 9 && extracted.getSlots().size() == 2, "Multi-slot extraction failed");
        h.assertTrue(slots.getAmountAsInt(0) == 0 && slots.getAmountAsInt(2) == 59, "Extracted the wrong amount");
        h.assertTrue(slots.getResource(1).equals(ItemResource.of(named)), "Different components must not be merged");
        for (var source : extracted.getSlots()) {
            h.assertTrue(source.returnStack().isEmpty(), "Could not return to original slot");
        }
        h.assertTrue(slots.getAmountAsInt(0) == 4 && slots.getAmountAsInt(2) == 64, "Lost or duplicated items");
        first.set(0, ItemResource.of(input), 63);
        h.assertTrue(manager.insertStack(input).getCount() == 5 && slots.getAmountAsInt(0) == 64, "Partial insertion");
        h.assertTrue(manager.insertStack(input).getCount() == 6, "Full inventory must return all items");
        h.succeed();
    }

    private static void wand(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var wand = new ItemStack(ItemsRegistry.DOMINION_ROD.get());
        var lines = wand.getTooltipLines(Item.TooltipContext.of(h.getLevel()), player, TooltipFlag.NORMAL);
        for (var key : List.of("ars_nouveau.dominion_wand.no_entity", "ars_nouveau.dominion_wand.no_location")) {
            long count = lines.stream().filter(line -> line.getContents() instanceof TranslatableContents text
                    && key.equals(text.getKey())).count();
            h.assertTrue(count == 1, key + " added " + count + " times");
        }
        var target = new IWandable() {
            int first;
            int last;

            @Override
            public void onLocalConnectionFirst(@Nullable BlockPos pos, @Nullable Direction face,
                                               @Nullable LivingEntity entity, Player owner) {
                h.assertTrue(BlockPos.ZERO.equals(pos) && face == Direction.WEST, "Lost the block position or face");
                first++;
            }

            @Override
            public void onLocalConnectionLast(@Nullable BlockPos pos, @Nullable Direction face,
                                              @Nullable LivingEntity entity, Player owner) {
                h.assertTrue(pos == null && face == null && entity == player, "Lost the entity target");
                last++;
            }
        };
        var dimension = player.level().dimension();
        var other = dimension.equals(Level.NETHER) ? Level.OVERWORLD : Level.NETHER;
        target.onFinishedConnectionFirst(GlobalPos.of(other, BlockPos.ZERO), Direction.WEST, null, player);
        target.onFinishedConnectionLast((GlobalPos) null, null, player);
        h.assertTrue(target.first == 0 && target.last == 0, "Accepted a remote or missing target");
        target.onFinishedConnectionFirst(GlobalPos.of(dimension, BlockPos.ZERO), Direction.WEST, null, player);
        target.onFinishedConnectionLast((GlobalPos) null, player, player);
        h.assertTrue(target.first == 1 && target.last == 1, "Local targets must be notified exactly once");
        h.succeed();
    }
}
