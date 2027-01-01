package com.hollingsworth.arsnouveau;

import com.hollingsworth.arsnouveau.common.block.tile.RelayWarpTile;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Warpers lose Source over distance, as the guidebook says. */
@EventBusSubscriber(modid = ArsNouveau.MODID)
public final class RelayWarpTest {
    private static final Identifier ID = ArsNouveau.prefix("warper_loss");
    private static final int TRANSFERS = 1000, SENT = 1000, AFTER_LOSS = 700;

    private RelayWarpTest() {}

    @SubscribeEvent
    public static void registerFunction(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, ID, () -> RelayWarpTest::loss);
    }

    @SubscribeEvent
    public static void registerTest(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(ArsNouveau.prefix("relays"));
        event.registerTest(ID, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, ID),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 100, 0, true)));
    }

    /** Each block beyond 30 adds 1% to the chance that 30% is lost. */
    private static void loss(GameTestHelper h) {
        int near = losses(h, 30), middle = losses(h, 80), far = losses(h, 130);
        h.assertTrue(near == 0, "No loss over 30 blocks, but " + near + " of " + TRANSFERS + " transfers lost Source");
        h.assertTrue(middle > 400 && middle < 600, "A chance of 50% over 80 blocks, but " + middle + " of " + TRANSFERS + " transfers lost Source");
        h.assertTrue(far == TRANSFERS, "Always a loss over 130 blocks, but only " + far + " of " + TRANSFERS + " transfers lost Source");

        // The same in the relay's own tick
        var sender = warper(h, 0);
        var receiver = warper(h, 130);
        sender.setSendTo(receiver.getBlockPos());
        sender.setSource(SENT);
        h.succeedWhen(() -> {
            h.assertTrue(sender.getSource() == 0 && receiver.getSource() == AFTER_LOSS,
                    "Keeps " + sender.getSource() + " and delivers " + receiver.getSource() + " of " + SENT + " Source");
            h.setBlock(above(130), Blocks.AIR);
        });
    }

    /** How many transfers to a Warper that many blocks above lose Source. */
    private static int losses(GameTestHelper h, int distance) {
        var sender = warper(h, 0);
        var receiver = warper(h, distance);
        h.assertTrue(sender.setSendTo(receiver.getBlockPos()), "Links over " + distance + " blocks");
        int losses = 0;
        for (int i = 0; i < TRANSFERS; i++) {
            sender.setSource(SENT);
            receiver.setSource(0);
            sender.processToList();
            int arrived = receiver.getSource();
            h.assertTrue(sender.getSource() == 0 && (arrived == SENT || arrived == AFTER_LOSS),
                    "Keeps " + sender.getSource() + " and delivers " + arrived + " of " + SENT + " Source");
            if (arrived == AFTER_LOSS) losses++;
        }
        sender.clearPos();
        h.setBlock(above(distance), Blocks.AIR);
        return losses;
    }

    private static RelayWarpTile warper(GameTestHelper h, int height) {
        h.setBlock(above(height), BlockRegistry.RELAY_WARP.get());
        return h.getBlockEntity(above(height), RelayWarpTile.class);
    }

    private static BlockPos above(int height) {
        return new BlockPos(0, height, 0);
    }
}
