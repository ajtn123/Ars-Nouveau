package com.hollingsworth.arsnouveau.client.patchouli;

import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.common.crafting.recipes.GlyphRecipe;
import com.hollingsworth.arsnouveau.common.items.Glyph;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public class GlyphProcessor implements IComponentProcessor {

    RecipeHolder<? extends GlyphRecipe> holder;

    @Override
    public void setup(Level level, IVariableProvider variables) {
        String recipeID = variables.get("recipe", level.registryAccess()).asString();
        holder = RecipeLookup.byKey(level, RecipeRegistry.GLYPH_TYPE.get(), Identifier.tryParse(recipeID)).orElse(null);
    }

    @Override
    public IVariable process(Level level,  String s) {
        if (holder == null)
            return null;
        var recipe = holder.value();
        if (s.equals("tier")) {
            return IVariable.wrap(Component.translatable("ars_nouveau.spell_tier", Component.translatable("ars_nouveau.spell_tier." + recipe.getSpellPart().getConfigTier().value)).getString(), level.registryAccess());
        }
        if (s.equals("schools")) {
            AbstractSpellPart part = ((Glyph) recipe.getOutput().getItem()).spellPart;
            Component schools = ComponentUtils.formatList(part.spellSchools,
                    Component.translatable("ars_nouveau.list_separator"), SpellSchool::getTextComponent);
            return IVariable.wrap(Component.translatable("ars_nouveau.label",
                    Component.translatable("ars_nouveau.spell_schools"), schools).getString(), level.registryAccess());
        }
        if (s.equals("mana_cost")) {
            if (recipe.getOutput().getItem() instanceof Glyph) {
                int cost = ((Glyph) recipe.getOutput().getItem()).spellPart.getCastingCost();
                String amount = cost == 0 ? "none" : cost < 20 ? "low" : cost < 50 ? "medium" : "high";
                return IVariable.wrap(Component.translatable("ars_nouveau.label",
                        Component.translatable("ars_nouveau.casting_cost"),
                        Component.translatable("ars_nouveau.mana_cost." + amount)).getString(), level.registryAccess());
            }
            return IVariable.wrap("", level.registryAccess());
        }
        return null;
    }
}

