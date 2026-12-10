package com.hollingsworth.arsnouveau.common.mixin.camera;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface SkyWeatherRendererAccessor {
    @Accessor("weatherEffectRenderer")
    WeatherEffectRenderer arsNouveau$getWeatherRenderer();
}
