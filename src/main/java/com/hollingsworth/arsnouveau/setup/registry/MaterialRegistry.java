package com.hollingsworth.arsnouveau.setup.registry;

import com.hollingsworth.arsnouveau.ArsNouveau;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public class MaterialRegistry {
    public static final TagKey<Item> REPAIRS_MAGE_ARMOR = TagKey.create(Registries.ITEM, ArsNouveau.prefix("repairs_mage_armor"));
    public static final ArmorMaterial LIGHT = create("an_light", 20, 1, 3, 5, 2);
    public static final ArmorMaterial MEDIUM = create("an_medium", 25, 2, 5, 6, 2);
    public static final ArmorMaterial HEAVY = create("an_heavy", 35, 3, 6, 8, 3);

    private static ArmorMaterial create(String name, int durability, int boots, int leggings, int chestplate, int helmet) {
        return new ArmorMaterial(durability, Map.of(
                ArmorType.BOOTS, boots,
                ArmorType.LEGGINGS, leggings,
                ArmorType.CHESTPLATE, chestplate,
                ArmorType.HELMET, helmet,
                ArmorType.BODY, 4
        ), 30, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0f, 0.0f, REPAIRS_MAGE_ARMOR,
                ResourceKey.create(EquipmentAssets.ROOT_ID, ArsNouveau.prefix(name)));
    }
}
