package com.hollingsworth.arsnouveau.common.capability;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

public class ManaData implements ValueIOSerializable {

    private double mana;

    private int maxMana;

    private int glyphBonus;

    private int bookTier;

    private float reservedMana;


    public double getMana() {
        return mana;
    }

    public void setMana(double mana) {
        this.mana = mana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
    }

    public int getGlyphBonus() {
        return glyphBonus;
    }

    public void setGlyphBonus(int glyphBonus) {
        this.glyphBonus = glyphBonus;
    }

    public int getBookTier() {
        return bookTier;
    }

    public void setBookTier(int bookTier) {
        this.bookTier = bookTier;
    }

    public float getReservedMana() {
        return reservedMana;
    }

    public void setReservedMana(float reservedMana) {
        this.reservedMana = reservedMana;
    }

    @Override
    public void serialize(ValueOutput output) {
        output.putDouble("current", getMana());
        output.putInt("max", getMaxMana());
        output.putInt("glyph", getGlyphBonus());
        output.putInt("book_tier", getBookTier());
        output.putFloat("reserved", getReservedMana());
    }

    @Override
    public void deserialize(ValueInput input) {
        setMaxMana(input.getIntOr("max", 0));
        setMana(input.getDoubleOr("current", 0));
        setBookTier(input.getIntOr("book_tier", 0));
        setGlyphBonus(input.getIntOr("glyph", 0));
        setReservedMana(input.getFloatOr("reserved", 0));
    }
}
