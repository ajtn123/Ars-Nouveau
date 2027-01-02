package com.hollingsworth.arsnouveau.api.registry;

import com.hollingsworth.arsnouveau.api.spell.AbstractCaster;
import com.hollingsworth.arsnouveau.api.spell.ItemCasterProvider;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.concurrent.ConcurrentHashMap;

public class SpellCasterRegistry {

    private static final ConcurrentHashMap<Identifier, ItemCasterProvider> MAP = new ConcurrentHashMap<>();

    static{
        register(ItemsRegistry.NOVICE_SPELLBOOK, (stack) -> stack.get(DataComponentRegistry.SPELL_CASTER));
        register(ItemsRegistry.APPRENTICE_SPELLBOOK, (stack) -> stack.get(DataComponentRegistry.SPELL_CASTER));
        register(ItemsRegistry.ARCHMAGE_SPELLBOOK, (stack) -> stack.get(DataComponentRegistry.SPELL_CASTER));
        register(ItemsRegistry.CREATIVE_SPELLBOOK, (stack) -> stack.get(DataComponentRegistry.SPELL_CASTER));
        register(ItemsRegistry.SCRY_CASTER, (stack) -> stack.get(DataComponentRegistry.SCRY_CASTER));
        register(ItemsRegistry.CASTER_TOME, (stack) -> stack.get(DataComponentRegistry.TOME_CASTER));
        register(ItemsRegistry.SPELL_PARCHMENT, (stack) -> stack.get(DataComponentRegistry.SPELL_CASTER));
    }

    public static @Nullable AbstractCaster<?> from(ItemStack stack){
        return MAP.getOrDefault(stack.typeHolder().unwrapKey().orElseThrow().identifier(), (s) -> s.get(DataComponentRegistry.SPELL_CASTER)).getSpellCaster(stack);
    }

    public static boolean hasCaster(ItemStack stack) {
        return MAP.containsKey(stack.typeHolder().unwrapKey().orElseThrow().identifier());
    }

    public static void register(ItemLike itemLike, ItemCasterProvider provider){
        MAP.put(BuiltInRegistries.ITEM.getResourceKey(itemLike.asItem()).orElseThrow().identifier(), provider);
    }

    public static void register(Identifier location, ItemCasterProvider provider){
        MAP.put(location, provider);
    }
}
