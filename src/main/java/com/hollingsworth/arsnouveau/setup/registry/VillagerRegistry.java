package com.hollingsworth.arsnouveau.setup.registry;

import com.google.common.collect.ImmutableSet;
import com.hollingsworth.arsnouveau.ArsNouveau;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class VillagerRegistry {

    private static final String ARS_TRADER = "shady_wizard";

    public static final DeferredRegister<VillagerProfession> VILLAGERS = DeferredRegister.create(BuiltInRegistries.VILLAGER_PROFESSION, ArsNouveau.MODID);
    public static final DeferredRegister<PoiType> POIs = DeferredRegister.create(BuiltInRegistries.POINT_OF_INTEREST_TYPE, ArsNouveau.MODID);

    public static final DeferredHolder<PoiType, PoiType> ARCANE_POI = POIs.register("arcane_poi", () -> new PoiType(ImmutableSet.copyOf(BlockRegistry.ARCANE_CORE_BLOCK.get().getStateDefinition().getPossibleStates()),1,1));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> SHARDS_TRADER = VILLAGERS.register(ARS_TRADER,
            () -> new VillagerProfession(
                    Component.translatable("entity.minecraft.villager.ars_nouveau.shady_wizard"),
                    poi -> poi.is(ARCANE_POI.getKey()), poi -> poi.is(ARCANE_POI.getKey()), ImmutableSet.of(), ImmutableSet.of(),
                    SoundEvents.VILLAGER_WORK_CLERIC, Int2ObjectMap.ofEntries(
                            Int2ObjectMap.entry(1, trades(1)), Int2ObjectMap.entry(2, trades(2)), Int2ObjectMap.entry(3, trades(3)),
                            Int2ObjectMap.entry(4, trades(4)), Int2ObjectMap.entry(5, trades(5)))));

    private static ResourceKey<TradeSet> trades(int level) {
        return ResourceKey.create(Registries.TRADE_SET, ArsNouveau.prefix(ARS_TRADER + "/level_" + level));
    }

}
