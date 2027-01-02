package com.hollingsworth.arsnouveau.common.spell.augment;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.spell.SpellTier;
import com.hollingsworth.arsnouveau.common.lib.GlyphLib;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class AugmentDurationDown extends AbstractAugment {
    public static AugmentDurationDown INSTANCE = new AugmentDurationDown();

    private AugmentDurationDown() {
        super(GlyphLib.AugmentReduceTime, "Reduce Time");
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.TWO;
    }


    @Override
    public int getDefaultManaCost() {
        return 15;
    }

    @Override
    public SpellStats.Builder applyModifiers(SpellStats.Builder builder, AbstractSpellPart spellPart, HitResult hit,
                                             Level world, LivingEntity shooter, SpellContext context) {
        builder.addDurationModifier(-1.0d);
        return builder;
    }

    @Override
    public String getBookDescription() {
        return "Reduces the duration of spells such as potion effects, Delay, Redstone Signal, and others.";
    }
}
