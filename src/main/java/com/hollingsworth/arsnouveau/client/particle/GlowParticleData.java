package com.hollingsworth.arsnouveau.client.particle;

import net.minecraft.core.particles.ParticleOptions;

@Deprecated
public class GlowParticleData {

    public static ParticleOptions createData(ParticleColor color) {
        return new ColorParticleTypeData(color);
    }

    public static ParticleOptions createData(ParticleColor color, boolean disableDepthTest) {
        return new ColorParticleTypeData(color, disableDepthTest);
    }

    public static ParticleOptions createData(ParticleColor color, boolean disableDepthTest, float size, float alpha, int age) {
        return new ColorParticleTypeData(color, disableDepthTest, size, alpha, age);
    }

    public static ParticleOptions createData(ParticleColor color, float size, float alpha, int age) {
        return new ColorParticleTypeData(color, size, alpha, age);
    }
}
