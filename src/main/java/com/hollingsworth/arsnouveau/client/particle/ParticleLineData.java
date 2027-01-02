package com.hollingsworth.arsnouveau.client.particle;

import net.minecraft.core.particles.ParticleOptions;

import java.util.Random;

@Deprecated
public class ParticleLineData {

    public static Random random = new Random();

    public static ParticleOptions createData(ParticleColor color) {
        return new ColoredDynamicTypeData(color);
    }

    public static ParticleOptions createData(ParticleColor color, float scale, int age) {
        return new ColoredDynamicTypeData(color, scale, age);
    }
}
