package com.hollingsworth.arsnouveau;

import com.hollingsworth.arsnouveau.common.block.SourceBerryBush;
import com.hollingsworth.arsnouveau.common.datagen.BlockTagProvider;
import com.hollingsworth.arsnouveau.common.entity.AmethystGolem;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.hollingsworth.arsnouveau.common.entity.goal.carbuncle.StarbyTransportBehavior;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Map;
import java.util.function.Consumer;

/** Starbuncles and Amethyst Golems get to chests, items and beds on different ways. */
@EventBusSubscriber(modid = ArsNouveau.MODID)
public final class SummonMovementTest {
    private static final int LENGTH = 48, WIDTH = 15, MIDDLE = WIDTH / 2, TIMEOUT = 1500;
    private static final BlockPos SOURCE = new BlockPos(2, 1, MIDDLE), START = new BlockPos(4, 1, MIDDLE), TARGET = new BlockPos(20, 1, MIDDLE);
    private static final Map<String, Consumer<GameTestHelper>> SCENES = Map.ofEntries(
            Map.entry("far", SummonMovementTest::far),
            Map.entry("road", h -> road(h, 4, Blocks.DIRT_PATH, null)),
            Map.entry("chosen_road", h -> road(h, 2, Blocks.GOLD_BLOCK, Blocks.GOLD_BLOCK)),
            Map.entry("ladder", h -> climb(h, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST),
                    Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST))),
            Map.entry("vines", h -> climb(h, Blocks.VINE.defaultBlockState().setValue(VineBlock.EAST, true),
                    Blocks.VINE.defaultBlockState().setValue(VineBlock.WEST, true))),
            Map.entry("door", SummonMovementTest::door),
            Map.entry("crawl", SummonMovementTest::crawl),
            Map.entry("steps", SummonMovementTest::steps),
            Map.entry("water", SummonMovementTest::water),
            Map.entry("maze", SummonMovementTest::maze),
            Map.entry("obstacles", SummonMovementTest::obstacles),
            Map.entry("shulker", SummonMovementTest::shulker),
            Map.entry("shelf", SummonMovementTest::shelf),
            Map.entry("pen", SummonMovementTest::pen),
            Map.entry("crowd", SummonMovementTest::crowd),
            Map.entry("bed", SummonMovementTest::bed),
            Map.entry("item", SummonMovementTest::item),
            Map.entry("berries", SummonMovementTest::berries),
            Map.entry("golem", SummonMovementTest::golem),
            Map.entry("golem_home", SummonMovementTest::golemHome));

    private SummonMovementTest() {}

    @SubscribeEvent
    public static void registerScenes(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> SCENES.forEach((name, scene) -> registry.register(ArsNouveau.prefix(name), scene)));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(ArsNouveau.prefix("movement"));
        for (String name : SCENES.keySet()) {
            var id = ArsNouveau.prefix(name);
            var room = ArsNouveau.prefix(name.equals("far") ? "track" : "hall");
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id),
                    new TestData<>(environment, room, TIMEOUT, 0, true)));
        }
    }

    /** The target is farther away than one search reaches. */
    private static void far(GameTestHelper h) {
        carries(h, porter(h, new BlockPos(4, 1, 2), new BlockPos(2, 1, 2), new BlockPos(109, 1, 2)), new BlockPos(109, 1, 2));
    }

    /** A road runs beside the straight way. */
    private static void road(GameTestHelper h, int offset, Block road, Block chosen) {
        var target = new BlockPos(30, 1, MIDDLE);
        fill(h, 5, 0, MIDDLE - offset, 5, 0, MIDDLE, road);
        fill(h, 27, 0, MIDDLE - offset, 27, 0, MIDDLE, road);
        fill(h, 5, 0, MIDDLE - offset, 27, 0, MIDDLE - offset, road);
        var starby = porter(h, START, SOURCE, target);
        starby.data.pathBlock = chosen;
        int[] ticks = new int[2];
        for (int tick = 1; tick < TIMEOUT; tick++) h.runAtTickTime(tick, () -> {
            if (starby.getHeldStack().isEmpty()) return;
            ticks[0]++;
            if (h.getLevel().getBlockState(starby.getOnPos()).is(road)) ticks[1]++;
        });
        h.succeedWhen(() -> {
            h.assertContainerContains(target, Items.DIRT);
            h.assertTrue(ticks[1] > ticks[0] * 0.8, "Walks on the road, " + ticks[1] + " of " + ticks[0] + " ticks");
        });
    }

    /** A plateau is only open to those who climb up and down. */
    private static void climb(GameTestHelper h, BlockState up, BlockState down) {
        fill(h, 12, 1, 0, 20, 5, WIDTH - 1, Blocks.STONE);
        for (int y = 5; y > 0; y--) {
            h.setBlock(new BlockPos(11, y, MIDDLE), up);
            h.setBlock(new BlockPos(21, y, MIDDLE), down);
        }
        carries(h, porter(h, START, SOURCE, TARGET.east(8)), TARGET.east(8));
    }

    private static void door(GameTestHelper h) {
        wall(h, 10, 10);
        BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
        h.setBlock(new BlockPos(10, 1, MIDDLE), door);
        h.setBlock(new BlockPos(10, 2, MIDDLE), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        carries(h, porter(h, START, SOURCE, TARGET), TARGET);
    }

    /** The tunnel is one block high. */
    private static void crawl(GameTestHelper h) {
        wall(h, 10, 12);
        fill(h, 10, 1, MIDDLE, 12, 1, MIDDLE, Blocks.AIR);
        carries(h, porter(h, START, SOURCE, TARGET), TARGET);
    }

    private static void steps(GameTestHelper h) {
        int[] heights = {1, 2, 3, 4, 4, 4, 1};
        for (int i = 0; i < heights.length; i++) fill(h, 8 + i, 1, 0, 8 + i, heights[i], WIDTH - 1, Blocks.STONE);
        carries(h, porter(h, START, SOURCE, TARGET), TARGET);
    }

    private static void water(GameTestHelper h) {
        fill(h, 0, 1, 0, LENGTH - 1, 2, WIDTH - 1, Blocks.STONE);
        fill(h, 10, 1, 0, 16, 2, WIDTH - 1, Blocks.WATER);
        carries(h, porter(h, START.above(2), SOURCE.above(2), TARGET.above(2)), TARGET.above(2));
    }

    /** Walls with openings at alternating ends make the way about four times as long. */
    private static void maze(GameTestHelper h) {
        for (int i = 0; i < 9; i++) {
            int x = 6 + 4 * i, z = i % 2 * (WIDTH - 1);
            wall(h, x, x);
            fill(h, x, 1, z, x, 4, z, Blocks.AIR);
        }
        carries(h, porter(h, START, SOURCE, TARGET.east(25)), TARGET.east(25));
    }

    /** The game takes sourcelinks for passable. One row is low enough to step over, the other one has to be walked around. */
    private static void obstacles(GameTestHelper h) {
        fill(h, 8, 1, 0, 8, 1, WIDTH - 1, BlockRegistry.VOLCANIC_BLOCK.get());
        fill(h, 12, 1, 1, 12, 2, WIDTH - 1, BlockRegistry.VOLCANIC_BLOCK.get());
        carries(h, porter(h, START, SOURCE, TARGET), TARGET);
    }

    /** A tamed Starbuncle skips an obstacle that the search does not see. */
    private static void shulker(GameTestHelper h) {
        wall(h, 10, 12);
        fill(h, 10, 1, MIDDLE, 12, 2, MIDDLE, Blocks.AIR);
        h.spawnWithNoFreeWill(EntityType.SHULKER, new BlockPos(11, 1, MIDDLE));
        porter(h, START, SOURCE, TARGET);
        h.succeedWhen(() -> h.assertContainerContains(TARGET, Items.DIRT));
    }

    /** The chest hangs two blocks above the floor. */
    private static void shelf(GameTestHelper h) {
        wall(h, 21, 21);
        carries(h, porter(h, START, SOURCE, TARGET.above(2)), TARGET.above(2));
    }

    /** The chest stands in a pen with a closed gate. */
    private static void pen(GameTestHelper h) {
        fill(h, 16, 1, MIDDLE - 4, 24, 1, MIDDLE + 4, Blocks.OAK_FENCE);
        fill(h, 17, 1, MIDDLE - 3, 23, 1, MIDDLE + 3, Blocks.AIR);
        h.setBlock(new BlockPos(16, 1, MIDDLE), Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.EAST));
        var starby = porter(h, START, SOURCE, TARGET);
        h.runAtTickTime(600, () -> {
            h.assertContainerEmpty(TARGET);
            h.assertTrue(h.relativePos(starby.blockPosition()).getX() < 16, "Stays outside");
            h.succeed();
        });
    }

    private static void crowd(GameTestHelper h) {
        porter(h, START, SOURCE, TARGET);
        var source = h.getBlockEntity(SOURCE, ChestBlockEntity.class);
        for (int i = 0; i < 24; i++) source.setItem(i, new ItemStack(Items.DIRT, 64));
        for (int i = 0; i < 7; i++) sendOn(h, starbuncle(h, new BlockPos(5 + i % 3, 1, 3 + i)), SOURCE, TARGET);
        h.succeedWhen(() -> h.assertTrue(h.getBlockEntity(TARGET, ChestBlockEntity.class).countItem(Items.DIRT) == 24 * 64, "All stacks arrive"));
    }

    private static void bed(GameTestHelper h) {
        h.setBlock(TARGET, BlockRegistry.ORANGE_SBED.get());
        var starby = starbuncle(h, START);
        starby.data.bedPos = h.absolutePos(TARGET);
        h.succeedWhen(() -> h.assertTrue(h.getLevel().getBlockState(starby.blockPosition()).is(BlockTagProvider.SUMMON_SLEEPABLE), "Is on its bed"));
    }

    private static void item(GameTestHelper h) {
        collector(h);
        h.spawnItem(Items.DIRT, new Vec3(10.5, 1, MIDDLE + 0.5));
        h.succeedWhen(() -> h.assertContainerContains(SOURCE, Items.DIRT));
    }

    private static void berries(GameTestHelper h) {
        collector(h);
        h.setBlock(new BlockPos(11, 1, MIDDLE), BlockRegistry.SOURCEBERRY_BUSH.get().defaultBlockState().setValue(SourceBerryBush.AGE, 3));
        Item berry = BlockRegistry.SOURCEBERRY_BUSH.asItem();
        h.succeedWhen(() -> h.assertContainerContains(SOURCE, berry));
    }

    private static void golem(GameTestHelper h) {
        golem(h, START.east(3)).setHeldStack(new ItemStack(Items.AMETHYST_SHARD, 8));
        h.succeedWhen(() -> h.assertContainerContains(START.east(3), Items.AMETHYST_SHARD));
    }

    private static void golemHome(GameTestHelper h) {
        var golem = golem(h, TARGET);
        h.succeedWhen(() -> h.assertTrue(golem.blockPosition().closerThan(h.absolutePos(TARGET), 6), "Is back home"));
    }

    private static void fill(GameTestHelper h, int fromX, int fromY, int fromZ, int toX, int toY, int toZ, Block block) {
        BlockPos.betweenClosed(fromX, fromY, fromZ, toX, toY, toZ).forEach(pos -> h.setBlock(pos, block));
    }

    private static void wall(GameTestHelper h, int fromX, int toX) {
        fill(h, fromX, 1, 0, toX, 4, WIDTH - 1, Blocks.STONE);
    }

    private static Starbuncle starbuncle(GameTestHelper h, BlockPos start) {
        var starby = new Starbuncle(h.getLevel(), true);
        starby.setPos(Vec3.atBottomCenterOf(h.absolutePos(start)));
        h.getLevel().addFreshEntity(starby);
        starby.restoreFromTag();
        return starby;
    }

    private static void sendOn(GameTestHelper h, Starbuncle starby, BlockPos source, BlockPos target) {
        var transport = (StarbyTransportBehavior) starby.dynamicBehavior;
        if (source != null) transport.addFromPos(h.absolutePos(source));
        transport.addToPos(h.absolutePos(target));
    }

    /** A Starbuncle that puts what it finds into the chest behind it. */
    private static void collector(GameTestHelper h) {
        h.setBlock(SOURCE, Blocks.CHEST);
        sendOn(h, starbuncle(h, START), null, SOURCE);
    }

    /** A Starbuncle that carries a stack of dirt from one chest to another one. */
    private static Starbuncle porter(GameTestHelper h, BlockPos start, BlockPos source, BlockPos target) {
        h.setBlock(source, Blocks.CHEST);
        h.setBlock(target, Blocks.CHEST);
        h.getBlockEntity(source, ChestBlockEntity.class).setItem(0, new ItemStack(Items.DIRT, 64));
        var starby = starbuncle(h, start);
        sendOn(h, starby, source, target);
        return starby;
    }

    private static void carries(GameTestHelper h, Starbuncle starby, BlockPos target) {
        h.onEachTick(() -> h.assertFalse(starby.getNavigation().isStuck(), "Got stuck"));
        h.succeedWhen(() -> h.assertContainerContains(target, Items.DIRT));
    }

    private static AmethystGolem golem(GameTestHelper h, BlockPos home) {
        h.setBlock(home, Blocks.CHEST);
        var golem = new AmethystGolem(ModEntities.AMETHYST_GOLEM.get(), h.getLevel());
        golem.setPos(Vec3.atBottomCenterOf(h.absolutePos(START)));
        golem.setHome(h.absolutePos(home));
        h.getLevel().addFreshEntity(golem);
        return golem;
    }
}
