package com.hollingsworth.arsnouveau.common.armor;

import org.jetbrains.annotations.NotNull;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.item.ItemTooltip;
import com.hollingsworth.arsnouveau.api.perk.ITickablePerk;
import com.hollingsworth.arsnouveau.api.perk.PerkAttributes;
import com.hollingsworth.arsnouveau.api.perk.PerkInstance;
import com.hollingsworth.arsnouveau.api.util.PerkUtil;
import com.hollingsworth.arsnouveau.client.renderer.item.ArmorRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel;
import com.hollingsworth.arsnouveau.common.crafting.recipes.IDyeable;
import com.hollingsworth.arsnouveau.common.items.data.ArmorPerkHolder;
import com.hollingsworth.arsnouveau.common.perk.RepairingPerk;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.arsnouveau.setup.registry.MaterialRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@EventBusSubscriber(modid = ArsNouveau.MODID)
public class AnimatedMagicArmor extends Item implements IDyeable, GeoItem, ItemTooltip {
    public GeoModel<AnimatedMagicArmor> model;
    private final ArmorType type;

    public AnimatedMagicArmor(ArmorMaterial material, ArmorType slot, Properties properties, GeoModel<AnimatedMagicArmor> model) {
        super(properties.humanoidArmor(material, slot));
        this.type = slot;
        this.model = model;
    }

    public AnimatedMagicArmor(ArmorMaterial material, ArmorType slot, GeoModel<AnimatedMagicArmor> model) {
        this(material, slot, ItemsRegistry.defaultItemProperties()
                .component(DataComponentRegistry.ARMOR_PERKS, new ArmorPerkHolder()), model);
    }

    public static AnimatedMagicArmor light(ArmorType slot) {
        return new AnimatedMagicArmor(MaterialRegistry.LIGHT, slot,
                new GenericModel<AnimatedMagicArmor>("light_armor", "item/light_armor").withEmptyAnim());
    }

    public static AnimatedMagicArmor medium(ArmorType slot) {
        return new AnimatedMagicArmor(MaterialRegistry.MEDIUM, slot,
                new GenericModel<AnimatedMagicArmor>("medium_armor", "item/medium_armor").withEmptyAnim());
    }

    public static AnimatedMagicArmor heavy(ArmorType slot) {
        return new AnimatedMagicArmor(MaterialRegistry.HEAVY, slot,
                new GenericModel<AnimatedMagicArmor>("heavy_armor", "item/heavy_armor").withEmptyAnim());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (slot != type.getSlot() || !(owner instanceof LivingEntity living)) {
            return;
        }
        RepairingPerk.attemptRepair(stack, living);
        var perkHolder = PerkUtil.getPerkHolder(stack);
        if (perkHolder == null) {
            return;
        }
        for (PerkInstance instance : perkHolder.getPerkInstances(stack)) {
            if (instance.getPerk() instanceof ITickablePerk tickablePerk) {
                tickablePerk.tick(stack, level, living, instance);
            }
        }
    }

    @SubscribeEvent
    public static void addPerkAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof AnimatedMagicArmor armor)) {
            return;
        }
        var perkHolder = PerkUtil.getPerkHolder(stack);
        if (perkHolder == null) {
            return;
        }

        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(armor.type.getSlot());
        ItemAttributeModifiers additional = ItemAttributeModifiers.EMPTY;
        for (PerkInstance instance : perkHolder.getPerkInstances(stack)) {
            additional = instance.getPerk().applyAttributeModifiers(additional, stack, instance.getSlot().value(), slotGroup);
        }
        for (ItemAttributeModifiers.Entry entry : additional.modifiers()) {
            event.replaceModifier(entry.attribute(), entry.modifier(), entry.slot());
        }
        event.replaceModifier(PerkAttributes.MAX_MANA,
                new AttributeModifier(ArsNouveau.prefix("max_mana_armor_" + armor.type.getName()),
                        30 * (perkHolder.getTier() + 1), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        event.replaceModifier(PerkAttributes.MANA_REGEN_BONUS,
                new AttributeModifier(ArsNouveau.prefix("mana_regen_armor_" + armor.type.getName()),
                        perkHolder.getTier() + 1, AttributeModifier.Operation.ADD_VALUE), slotGroup);
    }

    @Override
    public void appendItemDetails(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        var data = stack.get(DataComponentRegistry.ARMOR_PERKS);
        if (data != null) {
            tooltip.accept(Component.translatable("ars_nouveau.tier", data.getTier() + 1).withStyle(ChatFormatting.GOLD));
            List<Component> perks = new ArrayList<>();
            data.appendPerkTooltip(perks, stack);
            perks.forEach(tooltip);
        }
    }

    @Override
    public void onDye(ItemStack stack, DyeColor dyeColor) {
        var data = stack.get(DataComponentRegistry.ARMOR_PERKS);
        if(data == null){
            return;
        }
        stack.set(DataComponentRegistry.ARMOR_PERKS, data.setColor(dyeColor.getName()));
    }

    @Override
    public boolean makesPiglinsNeutral(@NotNull ItemStack stack, @NotNull LivingEntity wearer) {
        return true;
    }

    AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        GeoItem.super.createGeoRenderer(consumer);
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?, ?> renderer;

            @Override
            public GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack itemStack, EquipmentSlot equipmentSlot) {
                if(renderer == null){
                    renderer = new ArmorRenderer<>(getArmorModel());
                }
                return this.renderer;
            }
        });
    }

    public GeoModel<AnimatedMagicArmor> getArmorModel() {
        return model;
    }

    public String getColor(ItemStack object) {
        var perkHolder = PerkUtil.getPerkHolder(object);
        if(!(perkHolder instanceof ArmorPerkHolder data)){
            return "purple";
        }
        return data.getColor() == null || data.getColor().isEmpty() ? "purple" : data.getColor();
    }

    //needed to exclude armors that can't be upgraded via recipe from jei info
    public int getMinTier() {
        return 0;
    }
}
