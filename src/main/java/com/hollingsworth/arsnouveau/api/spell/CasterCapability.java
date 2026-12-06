package com.hollingsworth.arsnouveau.api.spell;

import com.hollingsworth.arsnouveau.common.util.ANCodecs;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

public interface CasterCapability<T extends SpellCaster> extends ValueIOSerializable {

    T getSpellCaster();

    void setSpellCaster(T caster);

    default T getSpellCaster(CompoundTag tag){
        Tag casterTag = tag.get("caster");
        if(casterTag == null){
            return getSpellCaster();
        }
        return ANCodecs.decode(getCodec(), casterTag);
    }

    Codec<T> getCodec();

    @Override
    default void serialize(ValueOutput output) {
        output.store("caster", getCodec(), getSpellCaster());
    }

    @Override
    default void deserialize(ValueInput input) {
        input.read("caster", getCodec()).ifPresent(this::setSpellCaster);
    }

    default Tag encode(){
        return ANCodecs.encode(getCodec(), getSpellCaster());
    }
}
