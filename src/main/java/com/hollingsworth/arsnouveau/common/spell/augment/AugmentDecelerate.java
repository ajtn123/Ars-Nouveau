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

public class AugmentDecelerate extends AbstractAugment {

    public static AugmentDecelerate INSTANCE = new AugmentDecelerate();

    public AugmentDecelerate() {
        super(GlyphLib.AugmentDecelerateID, "Decelerate");
    }

    @Override
    public SpellStats.Builder applyModifiers(SpellStats.Builder builder, AbstractSpellPart spellPart, HitResult hit,
                                             Level world, LivingEntity shooter, SpellContext context) {
        builder.addAccelerationModifier(-0.5F);
        return builder;
    }

    @Override
    public int getDefaultManaCost() {
        return 5;
    }

    @Override
    public SpellTier defaultTier() {
        return SpellTier.TWO;
    }

    @Override
    public String getBookDescription() {
        return "Reduces the speed of projectile spells.";
    }
}
