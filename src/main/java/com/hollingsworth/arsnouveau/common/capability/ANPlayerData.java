package com.hollingsworth.arsnouveau.common.capability;

import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ANPlayerData implements ValueIOSerializable {
    public Set<AbstractSpellPart> glyphs = new HashSet<>();

    public Set<FamiliarData> familiars = new HashSet<>();

    public Identifier lastSummonedFamiliar;

    @Override
    public void serialize(ValueOutput output) {
        ValueOutput glyphsTag = output.child("glyphs");
        List<AbstractSpellPart> glyphsList = glyphs.stream().toList();
        for (int i = 0; i < glyphsList.size(); i++) {
            glyphsTag.store("glyph" + i, Identifier.CODEC, glyphsList.get(i).getRegistryName());
        }
        glyphsTag.putInt("size", glyphsList.size());
        ValueOutput familiarsTag = output.child("familiars");
        List<FamiliarData> familiarsList = familiars.stream().toList();
        for (int i = 0; i < familiarsList.size(); i++) {
            familiarsTag.store("familiar" + i, CompoundTag.CODEC, familiarsList.get(i).toTag());
        }
        familiarsTag.putInt("size", familiarsList.size());
        output.storeNullable("lastSummonedFamiliar", Identifier.CODEC, lastSummonedFamiliar);
    }

    @Override
    public void deserialize(ValueInput input) {
        glyphs = new HashSet<>();
        familiars = new HashSet<>();

        ValueInput glyphsTag = input.childOrEmpty("glyphs");
        for (int i = 0; i < glyphsTag.getIntOr("size", 0); i++) {
            glyphsTag.read("glyph" + i, Identifier.CODEC).map(GlyphRegistry::getSpellPart).ifPresent(glyphs::add);
        }

        ValueInput familiarsTag = input.childOrEmpty("familiars");
        for (int i = 0; i < familiarsTag.getIntOr("size", 0); i++) {
            familiarsTag.read("familiar" + i, CompoundTag.CODEC).map(FamiliarData::new).ifPresent(familiars::add);
        }
        lastSummonedFamiliar = input.read("lastSummonedFamiliar", Identifier.CODEC).orElse(null);
    }
}
