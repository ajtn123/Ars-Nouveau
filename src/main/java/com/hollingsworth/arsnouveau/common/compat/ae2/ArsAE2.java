package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.AECapabilities;
import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackImportStrategy;
import appeng.api.features.P2PTunnelAttunement;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEBlockEntities;
import appeng.core.definitions.AEItems;
import appeng.items.parts.PartItem;
import appeng.items.storage.StorageTier;
import appeng.parts.misc.InterfacePart;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import com.hollingsworth.arsnouveau.setup.registry.CreativeTabRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;

public final class ArsAE2 {
    static final List<StorageTier> TIERS = List.of(StorageTier.SIZE_1K, StorageTier.SIZE_4K,
            StorageTier.SIZE_16K, StorageTier.SIZE_64K, StorageTier.SIZE_256K);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArsNouveau.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArsNouveau.MODID);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ArsNouveau.MODID);

    public static final ModConfigSpec CONFIG;
    static final ModConfigSpec.DoubleValue AE_PER_SOURCE;
    static final ModConfigSpec.IntValue OUTPUT_P2P_BUFFER;
    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("ae2");
        AE_PER_SOURCE = builder.defineInRange("aePerSource", 16.0, 0.01, 1_000_000.0);
        OUTPUT_P2P_BUFFER = builder.defineInRange("outputP2PBuffer", 1000, 1, Integer.MAX_VALUE);
        builder.pop();
        CONFIG = builder.build();
    }

    static final net.neoforged.neoforge.registries.DeferredBlock<SourceNetworkBlock> ME_JAR =
            BLOCKS.registerBlock("me_source_jar", props -> new SourceNetworkBlock(props, true), () -> Block.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).noOcclusion());
    static final net.neoforged.neoforge.registries.DeferredBlock<SourceNetworkBlock> ACCEPTOR =
            BLOCKS.registerBlock("source_acceptor", props -> new SourceNetworkBlock(props, false), () -> Block.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK));
    static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<SourceNetworkBlockEntity>> ME_JAR_TILE =
            TILES.register("me_source_jar", () -> new BlockEntityType<>((pos, state) -> new SourceNetworkBlockEntity(ArsAE2.ME_JAR_TILE.get(), pos, state, true), ME_JAR.get()));
    static final net.neoforged.neoforge.registries.DeferredHolder<BlockEntityType<?>, BlockEntityType<SourceNetworkBlockEntity>> ACCEPTOR_TILE =
            TILES.register("source_acceptor", () -> new BlockEntityType<>((pos, state) -> new SourceNetworkBlockEntity(ArsAE2.ACCEPTOR_TILE.get(), pos, state, false), ACCEPTOR.get()));

    static final net.neoforged.neoforge.registries.DeferredItem<Item> HOUSING = ITEMS.registerSimpleItem("source_cell_housing");
    static final net.neoforged.neoforge.registries.DeferredItem<SourceCells.CreativeCell> CREATIVE =
            ITEMS.registerItem("creative_source_cell", SourceCells.CreativeCell::new);
    static final net.neoforged.neoforge.registries.DeferredItem<PartItem<SourceTunnelPart>> SOURCE_TUNNEL =
            ITEMS.registerItem("source_p2p_tunnel", props -> new PartItem<>(props, SourceTunnelPart.class, SourceTunnelPart::new));
    static final net.neoforged.neoforge.registries.DeferredItem<PartItem<SpellTunnelPart>> SPELL_TUNNEL =
            ITEMS.registerItem("spell_p2p_tunnel", props -> new PartItem<>(props, SpellTunnelPart.class, SpellTunnelPart::new));
    static final net.neoforged.neoforge.registries.DeferredItem<PartItem<SourceAcceptorPart>> CABLE_ACCEPTOR =
            ITEMS.registerItem("cable_source_acceptor", props -> new PartItem<>(props, SourceAcceptorPart.class, SourceAcceptorPart::new));

    private ArsAE2() {}

    public static void init(IEventBus modBus) {
        for (StorageTier tier : TIERS) {
            ITEMS.registerItem("source_storage_cell_" + tier.namePrefix(), props -> new SourceCells.DriveCell(props, tier));
            ITEMS.registerItem("portable_source_cell_" + tier.namePrefix(), props -> new SourceCells.HandheldCell(props, tier));
        }
        ITEMS.registerSimpleBlockItem(ME_JAR);
        ITEMS.registerSimpleBlockItem(ACCEPTOR);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TILES.register(modBus);
        modBus.addListener(ArsAE2::registerKey);
        modBus.addListener(ArsAE2::registerCaps);
        modBus.addListener(ArsAE2::registerParts);
        modBus.addListener(ArsAE2::setup);
        modBus.addListener(ArsAE2::fillCreativeTab);
        NeoForge.EVENT_BUS.addListener(SpellTunnelPart::onSpellHit);
        if (FMLEnvironment.getDist().isClient()) {
            modBus.addListener(ArsAE2Client::registerRenderer);
        }
    }

    private static void registerKey(RegisterEvent event) {
        event.register(appeng.api.stacks.AEKeyType.REGISTRY_KEY, SourceKey.ID, () -> SourceKey.TYPE);
    }

    private static void registerCaps(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(CapabilityRegistry.SOURCE_CAPABILITY, ME_JAR_TILE.get(), (tile, side) -> tile.getSourceStorage());
        event.registerBlockEntity(CapabilityRegistry.SOURCE_CAPABILITY, ACCEPTOR_TILE.get(), (tile, side) -> tile.getSourceStorage());
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, ME_JAR_TILE.get(), (tile, ignored) -> tile);
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, ACCEPTOR_TILE.get(), (tile, ignored) -> tile);
        event.registerBlockEntity(CapabilityRegistry.SOURCE_CAPABILITY, AEBlockEntities.INTERFACE.get(),
                (tile, side) -> new InterfaceSourceStorage(tile.getInterfaceLogic().getStorage()));
    }

    private static void registerParts(RegisterPartCapabilitiesEvent event) {
        event.registerContext(CapabilityRegistry.SOURCE_CAPABILITY, side -> side);
        event.register(CapabilityRegistry.SOURCE_CAPABILITY, (part, side) -> part.getSourceStorage(), SourceAcceptorPart.class);
        event.register(CapabilityRegistry.SOURCE_CAPABILITY, (part, side) -> part.getExposedApi(), SourceTunnelPart.class);
        event.register(CapabilityRegistry.SOURCE_CAPABILITY,
                (part, side) -> new InterfaceSourceStorage(part.getInterfaceLogic().getStorage()), InterfacePart.class);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ME_JAR.get().setBlockEntity(SourceNetworkBlockEntity.class, ME_JAR_TILE.get(), null, SourceNetworkBlock::updateJar);
            ACCEPTOR.get().setBlockEntity(SourceNetworkBlockEntity.class, ACCEPTOR_TILE.get(), null, null);
            StorageCells.addCellHandler(SourceCells.CREATIVE_HANDLER);
            for (var entry : ITEMS.getEntries()) {
                Item item = entry.get();
                if (item instanceof SourceCells.DriveCell || item instanceof SourceCells.HandheldCell) {
                    Upgrades.add(AEItems.VOID_CARD, item, 1);
                }
                if (item instanceof SourceCells.HandheldCell) {
                    Upgrades.add(AEItems.ENERGY_CARD, item, 2);
                }
            }
            GenericSlotCapacities.register(SourceKey.TYPE, 10_000L);
            ContainerItemStrategy.register(SourceKey.TYPE, SourceKey.class, new SourceJarItems());
            StackImportStrategy.register(SourceKey.TYPE, SourceBuses::new);
            StackExportStrategy.register(SourceKey.TYPE, SourceBuses::new);
            ExternalStorageStrategy.register(SourceKey.TYPE, SourceBuses::new);
            P2PTunnelAttunement.registerAttunementTag(SOURCE_TUNNEL.get());
            P2PTunnelAttunement.registerAttunementTag(SPELL_TUNNEL.get());
        });
    }

    private static void fillCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (CreativeTabRegistry.BLOCKS.getKey().equals(event.getTabKey())) {
            ITEMS.getEntries().forEach(entry -> event.accept(entry.get()));
        }
    }
}
