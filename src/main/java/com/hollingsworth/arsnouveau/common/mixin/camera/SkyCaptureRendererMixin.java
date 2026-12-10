package com.hollingsworth.arsnouveau.common.mixin.camera;

import com.hollingsworth.arsnouveau.client.SkyTextureHandler;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public abstract class SkyCaptureRendererMixin {
    @Inject(method = {"getCloudsTarget", "getWeatherTarget"}, at = @At("HEAD"), cancellable = true)
    private void arsNouveau$useSkyTarget(CallbackInfoReturnable<RenderTarget> callback) {
        RenderTarget target = SkyTextureHandler.weatherTarget();
        if (target != null) {
            callback.setReturnValue(target);
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void arsNouveau$releaseSkyTarget(CallbackInfo callback) {
        SkyTextureHandler.release();
    }
}
