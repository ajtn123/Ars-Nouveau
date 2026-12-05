package com.hollingsworth.arsnouveau.api.perk;

import net.minecraft.resources.Identifier;

public abstract class Perk implements IPerk{
    private Identifier id;

    public Perk(Identifier key) {
        this.id = key;
    }

    public Identifier getRegistryName() {
        return id;
    }

}
